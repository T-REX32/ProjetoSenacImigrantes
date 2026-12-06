package controle.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import modelo.dao.trilha.TrilhaAlunoDAO;
import modelo.dao.trilha.TrilhaAlunoDAOImpl;

/** Progresso do imigrante nas trilhas. Somente leitura: a conclusão de aulas segue o fluxo já existente. */
@WebServlet("/minha-trilha")
public class MinhaTrilhaServlet extends IntegraServlet {
    private static final long serialVersionUID = 1L;
    private final TrilhaAlunoDAO dao = new TrilhaAlunoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = usuarioId(request);
        try {
            List<Map<String, Object>> minhas = dao.minhasTrilhas(id);
            Map<String, Object> selecionada = minhas.isEmpty() ? null : minhas.get(0);
            String pedido = request.getParameter("inscricao");
            if (pedido != null) {
                for (Map<String, Object> trilha : minhas) {
                    if (pedido.equals(String.valueOf(trilha.get("inscricaoId")))) {
                        selecionada = trilha;
                    }
                }
            }
            request.setAttribute("minhasTrilhas", minhas);
            request.setAttribute("selecionada", selecionada);
            if (selecionada != null) {
                request.setAttribute("aulasTrilha", dao.aulasDaTrilha(id, (Long) selecionada.get("trilhaId")));
            }
            request.setAttribute("disponiveis", dao.trilhasDisponiveis(id));
        } catch (SQLException e) {
            throw new ServletException("Não foi possível carregar sua trilha.", e);
        }
        exibir(request, response, "minha-trilha", "Minha trilha", "trilha");
    }
}
