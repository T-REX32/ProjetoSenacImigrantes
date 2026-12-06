package controle.servlet;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import modelo.dao.revisao.RevisaoDAO;
import modelo.dao.revisao.RevisaoDAOImpl;

/**
 * Painel do professor: seu conteúdo (RASCUNHO/EM_REVISAO/PUBLICADA/ARQUIVADA) e, para professor formado,
 * a fila de revisão. Quem revisa nunca é o autor, e a decisão negativa devolve o conteúdo a RASCUNHO com comentário.
 */
@WebServlet("/revisao")
public class RevisaoServlet extends IntegraServlet {
    private static final long serialVersionUID = 1L;
    private final RevisaoDAO dao = new RevisaoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = usuarioId(request);
        try {
            request.setAttribute("meus", dao.listarMeus(id));
            if ("PROFESSOR_FORMADO".equals(perfil(request))) {
                request.setAttribute("fila", dao.listarFila(id));
            }
        } catch (SQLException e) {
            throw new ServletException("Não foi possível carregar o seu conteúdo.", e);
        }
        exibir(request, response, "revisao", "Meu conteúdo e revisões", "revisao");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!csrfOk(request, response)) {
            return;
        }
        String acao = request.getParameter("acao");
        String tipo = request.getParameter("tipo");
        boolean formado = "PROFESSOR_FORMADO".equals(perfil(request));
        try {
            long conteudo = numero(request, "id");
            long usuario = usuarioId(request);
            if ("enviar".equals(acao)) {
                dao.enviarParaRevisao(tipo, conteudo, usuario);
                aviso(request, "Enviado para revisão de um professor formado.");
            } else if ("reabrir".equals(acao)) {
                dao.reabrir(tipo, conteudo, usuario);
                aviso(request, "Conteúdo reaberto como rascunho. Edite e envie para revisão novamente.");
            } else if ("arquivar".equals(acao)) {
                dao.arquivar(tipo, conteudo, usuario);
                aviso(request, "Conteúdo arquivado.");
            } else if (formado && "aprovar".equals(acao)) {
                dao.aprovar(tipo, conteudo, usuario);
                aviso(request, "Conteúdo aprovado e publicado.");
            } else if (formado && "ajustes".equals(acao)) {
                dao.solicitarAjustes(tipo, conteudo, usuario, request.getParameter("comentario"));
                aviso(request, "Ajustes solicitados. O conteúdo voltou para rascunho com o seu comentário.");
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        } catch (IllegalArgumentException e) {
            erro(request, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Não foi possível concluir a operação.", e);
        }
        irPara(request, response, "/revisao");
    }
}
