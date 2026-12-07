package controle.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import controle.seguranca.PermissaoUsuario;
import modelo.dao.encontro.EncontroDAO;
import modelo.dao.encontro.EncontroDAOImpl;
import modelo.entidade.dominio.AulaPresencial;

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
                List<AulaPresencial> aulas = dao.listarPublicadas(imigrante);
                request.setAttribute("aulas", aulas);
                prepararCalendario(request, aulas);
            }
        } catch (SQLException e) {
            throw new ServletException("Não foi possível carregar as aulas presenciais.", e);
        }
        exibir(request, response, "aulas-presenciais", "Aulas presenciais", "aulas");
    }

    private void prepararCalendario(HttpServletRequest request, List<AulaPresencial> aulas) {
        YearMonth mesAtual = YearMonth.now();
        DateTimeFormatter data = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter mes = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("pt", "BR"));
        Set<LocalDate> datasComAula = new HashSet<>();
        for (AulaPresencial aula : aulas) {
            LocalDate dataAula = LocalDate.parse(aula.getData(), data);
            if (YearMonth.from(dataAula).equals(mesAtual)) {
                datasComAula.add(dataAula);
            }
        }

        List<Map<String, Object>> dias = new ArrayList<>();
        int deslocamento = mesAtual.atDay(1).getDayOfWeek().getValue() % 7;
        for (int i = 0; i < deslocamento; i++) {
            dias.add(diaCalendario("", false));
        }
        for (int dia = 1; dia <= mesAtual.lengthOfMonth(); dia++) {
            LocalDate dataDia = mesAtual.atDay(dia);
            dias.add(diaCalendario(Integer.toString(dia), datasComAula.contains(dataDia)));
        }
        request.setAttribute("mesCalendario", mes.format(mesAtual.atDay(1)));
        request.setAttribute("diasCalendario", dias);
    }

    private Map<String, Object> diaCalendario(String dia, boolean temAula) {
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("dia", dia);
        resultado.put("temAula", temAula);
        return resultado;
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
