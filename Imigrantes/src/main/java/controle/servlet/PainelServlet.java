package controle.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import controle.seguranca.PermissaoUsuario;
import modelo.dao.encontro.EncontroDAO;
import modelo.dao.encontro.EncontroDAOImpl;
import modelo.dao.mensagem.MensagemDAO;
import modelo.dao.mensagem.MensagemDAOImpl;
import modelo.dao.revisao.RevisaoDAO;
import modelo.dao.revisao.RevisaoDAOImpl;
import modelo.dao.trilha.TrilhaAlunoDAO;
import modelo.dao.trilha.TrilhaAlunoDAOImpl;
import modelo.entidade.dominio.AulaPresencial;

/** Visão geral: o que mostrar depende do perfil, mas os dados são sempre filtrados no servidor. */
@WebServlet("/painel")
public class PainelServlet extends IntegraServlet {
    private static final long serialVersionUID = 1L;
    private final TrilhaAlunoDAO trilhas = new TrilhaAlunoDAOImpl();
    private final EncontroDAO encontros = new EncontroDAOImpl();
    private final MensagemDAO mensagens = new MensagemDAOImpl();
    private final RevisaoDAO revisoes = new RevisaoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String perfil = perfil(request);
        long id = usuarioId(request);
        try {
            if ("IMIGRANTE".equals(perfil)) {
                List<Map<String, Object>> minhas = trilhas.minhasTrilhas(id);
                request.setAttribute("trilhaAtual", minhas.isEmpty() ? null : minhas.get(0));
                List<AulaPresencial> proximas = encontros.listarPublicadas(id);
                request.setAttribute("proximas", proximas.size() > 2 ? proximas.subList(0, 2) : proximas);
            }
            if (PermissaoUsuario.ehProfessor(perfil) || "IMIGRANTE".equals(perfil)) {
                request.setAttribute("naoLidas", mensagens.totalNaoLidas(id));
            }
            if ("PROFESSOR_FORMADO".equals(perfil)) {
                request.setAttribute("filaRevisao", revisoes.listarFila(id).size());
            }
        } catch (SQLException e) {
            throw new ServletException("Não foi possível carregar a visão geral.", e);
        }
        exibir(request, response, "painel", "Visão geral", "painel");
    }
}
