package controle.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import modelo.dao.pontuacao.PontuacaoDAO;
import modelo.dao.pontuacao.PontuacaoDAOImpl;
import modelo.entidade.dominio.ResumoPontuacao;
import modelo.entidade.dominio.ResumoPontuacao.Selo;

@WebServlet("/conquistas")
public class ConquistasServlet extends IntegraServlet {
    private static final long serialVersionUID = 1L;
    private final PontuacaoDAO dao = new PontuacaoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            ResumoPontuacao resumo = dao.calcular(usuarioId(request));
            request.setAttribute("resumo", resumo);
            request.setAttribute("proximoSelo", proximoSelo(resumo.getSelos()));
        } catch (SQLException e) {
            throw new ServletException("Não foi possível calcular suas conquistas.", e);
        }
        exibir(request, response, "conquistas", "Minhas conquistas", "conquistas");
    }

    private Selo proximoSelo(List<Selo> selos) {
        Selo proximo = null;
        for (Selo selo : selos) {
            if (!selo.isConquistado()
                    && (proximo == null || selo.getPercentual() > proximo.getPercentual())) {
                proximo = selo;
            }
        }
        return proximo;
    }
}
