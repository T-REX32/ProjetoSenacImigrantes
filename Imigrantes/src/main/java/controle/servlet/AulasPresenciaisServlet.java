package controle.servlet;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import controle.seguranca.PermissaoUsuario;
import modelo.dao.encontro.EncontroDAO;
import modelo.dao.encontro.EncontroDAOImpl;

@WebServlet("/aulas-presenciais")
public class AulasPresenciaisServlet extends IntegraServlet {
    private static final long serialVersionUID = 1L;
    private final EncontroDAO dao = new EncontroDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String perfil = perfil(request);
        try {
            if (PermissaoUsuario.ehProfessor(perfil)) {
                request.setAttribute("minhasAulas", dao.listarDoProfessor(usuarioId(request)));
            } else {
                long imigrante = "IMIGRANTE".equals(perfil) ? usuarioId(request) : 0;
                request.setAttribute("aulas", dao.listarPublicadas(imigrante));
            }
        } catch (SQLException e) {
            throw new ServletException("Não foi possível carregar as aulas presenciais.", e);
        }
        exibir(request, response, "aulas-presenciais", "Aulas presenciais", "aulas");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!csrfOk(request, response)) {
            return;
        }
        String perfil = perfil(request);
        String acao = request.getParameter("acao");
        try {
            if ("IMIGRANTE".equals(perfil) && "inscrever".equals(acao)) {
                dao.inscrever(usuarioId(request), numero(request, "aula"));
                aviso(request, "Inscrição confirmada. Até lá!");
            } else if ("IMIGRANTE".equals(perfil) && "cancelar".equals(acao)) {
                dao.cancelarInscricao(usuarioId(request), numero(request, "aula"));
                aviso(request, "Inscrição cancelada.");
            } else if (PermissaoUsuario.ehProfessor(perfil) && "presenca".equals(acao)) {
                dao.confirmarPresenca(usuarioId(request), numero(request, "aula"), numero(request, "imigrante"));
                aviso(request, "Presença confirmada.");
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        } catch (IllegalArgumentException e) {
            erro(request, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Não foi possível concluir a operação.", e);
        }
        irPara(request, response, "/aulas-presenciais");
    }
}
