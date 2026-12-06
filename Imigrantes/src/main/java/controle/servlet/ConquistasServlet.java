package controle.servlet;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import modelo.dao.pontuacao.PontuacaoDAO;
import modelo.dao.pontuacao.PontuacaoDAOImpl;

@WebServlet("/conquistas")
public class ConquistasServlet extends IntegraServlet {
    private static final long serialVersionUID = 1L;
    private final PontuacaoDAO dao = new PontuacaoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("resumo", dao.calcular(usuarioId(request)));
        } catch (SQLException e) {
            throw new ServletException("Não foi possível calcular suas conquistas.", e);
        }
        exibir(request, response, "conquistas", "Minhas conquistas", "conquistas");
    }
}
