package controle.servlet;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import controle.seguranca.PermissaoUsuario;
import modelo.dao.feedback.FeedbackDAO;
import modelo.dao.feedback.FeedbackDAOImpl;

/** Imigrante envia (identificado); somente o professor responsável pela aula/trilha lê. */
@WebServlet("/feedback")
public class FeedbackServlet extends IntegraServlet {
    private static final long serialVersionUID = 1L;
    private final FeedbackDAO dao = new FeedbackDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String perfil = perfil(request);
        long id = usuarioId(request);
        try {
            if ("IMIGRANTE".equals(perfil)) {
                request.setAttribute("pendentes", dao.aulasPendentes(id));
                request.setAttribute("enviados", dao.doImigrante(id));
            } else if (PermissaoUsuario.ehProfessor(perfil)) {
                request.setAttribute("recebidos", dao.recebidos(id));
            }
        } catch (SQLException e) {
            throw new ServletException("Não foi possível carregar os feedbacks.", e);
        }
        exibir(request, response, "feedback", "IMIGRANTE".equals(perfil) ? "Meu feedback" : "Feedbacks recebidos",
                "feedback");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!csrfOk(request, response)) {
            return;
        }
        if (!"IMIGRANTE".equals(perfil(request))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            int nota;
            try {
                nota = Integer.parseInt(request.getParameter("nota"));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Escolha uma nota de 1 a 5.");
            }
            dao.enviar(usuarioId(request), numero(request, "aula"), nota, request.getParameter("comentario"));
            aviso(request, "Obrigado! Seu feedback foi enviado.");
        } catch (IllegalArgumentException e) {
            erro(request, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Não foi possível enviar o feedback.", e);
        }
        irPara(request, response, "/feedback");
    }
}
