package controle.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import controle.seguranca.MenuIntegra;
import controle.seguranca.PermissaoUsuario;
import controle.seguranca.TokenCsrf;
import modelo.dao.pontuacao.PontuacaoDAO;
import modelo.dao.pontuacao.PontuacaoDAOImpl;

/** Base das telas novas: menu lateral, token CSRF, avisos entre redirecionamentos e atalhos de sessão. */
public abstract class IntegraServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final PontuacaoDAO pontuacao = new PontuacaoDAOImpl();

    @SuppressWarnings("unchecked")
    protected Map<String, Object> usuario(HttpServletRequest request) {
        HttpSession sessao = request.getSession(false);
        return sessao == null ? null : (Map<String, Object>) sessao.getAttribute("usuarioLogado");
    }

    protected long usuarioId(HttpServletRequest request) {
        return ((Number) usuario(request).get("id")).longValue();
    }

    protected String perfil(HttpServletRequest request) {
        return (String) usuario(request).get("perfil");
    }

    protected void exibir(HttpServletRequest request, HttpServletResponse response, String visao,
            String titulo, String menuAtivo) throws ServletException, IOException {
        HttpSession sessao = request.getSession();
        request.setAttribute("tituloPagina", titulo);
        request.setAttribute("subtituloPagina", subtitulo(visao, perfil(request)));
        request.setAttribute("menuAtivo", menuAtivo);
        request.setAttribute("menu", MenuIntegra.itens(perfil(request)));
        request.setAttribute("csrf", TokenCsrf.obter(sessao));
        for (String chave : new String[] {"integraAviso", "integraErro"}) {
            Object valor = sessao.getAttribute(chave);
            if (valor != null) {
                request.setAttribute(chave, valor);
                sessao.removeAttribute(chave);
            }
        }
        if ("IMIGRANTE".equals(perfil(request))) {
            Object resumo = request.getAttribute("resumo");
            if (resumo != null) {
                request.setAttribute("resumoLateral", resumo);
            } else {
                try {
                    request.setAttribute("resumoLateral", pontuacao.calcular(usuarioId(request)));
                } catch (SQLException e) {
                    log("Não foi possível calcular a pontuação do menu lateral.", e);
                }
            }
        }
        request.getRequestDispatcher("/WEB-INF/views/" + visao + ".jsp").forward(request, response);
    }

    private String subtitulo(String visao, String perfil) {
        switch (visao) {
            case "painel":
                return "Um novo passo para aprender, se conectar e crescer.";
            case "minha-trilha":
                return "Aprenda no seu ritmo, com apoio em cada etapa.";
            case "aulas-presenciais":
                return PermissaoUsuario.ehProfessor(perfil)
                        ? "Acompanhe suas aulas e confirme a presença dos participantes."
                        : "Aprenda de perto. Conheça pessoas. Crie novas conexões.";
            case "conquistas":
                return "Pequenos passos. Histórias que merecem ser celebradas.";
            case "mensagens":
                return "Há sempre espaço para uma boa conversa.";
            case "feedback":
                return PermissaoUsuario.ehProfessor(perfil)
                        ? "Acompanhe as avaliações dos alunos sobre suas aulas."
                        : "Avalie suas aulas e acompanhe os feedbacks enviados.";
            case "revisao":
                return "Crie, acompanhe e revise seu conteúdo.";
            default:
                return "";
        }
    }

    protected boolean csrfOk(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!TokenCsrf.valido(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Sessão expirada. Recarregue a página e tente novamente.");
            return false;
        }
        return true;
    }

    protected long numero(HttpServletRequest request, String nome) {
        String valor = request.getParameter(nome);
        try {
            long numero = Long.parseLong(valor == null ? "" : valor.trim());
            if (numero <= 0) {
                throw new NumberFormatException();
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Identificador inválido.");
        }
    }

    protected void aviso(HttpServletRequest request, String mensagem) {
        request.getSession().setAttribute("integraAviso", mensagem);
    }

    protected void erro(HttpServletRequest request, String mensagem) {
        request.getSession().setAttribute("integraErro", mensagem);
    }

    protected void irPara(HttpServletRequest request, HttpServletResponse response, String caminho)
            throws IOException {
        response.sendRedirect(request.getContextPath() + caminho);
    }
}
