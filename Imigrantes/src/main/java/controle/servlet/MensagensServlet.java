package controle.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import modelo.dao.mensagem.MensagemDAO;
import modelo.dao.mensagem.MensagemDAOImpl;
import modelo.entidade.dominio.Contato;

/** Chat imigrante <-> professor responsável. A autorização é conferida a cada requisição. */
@WebServlet("/mensagens")
public class MensagensServlet extends IntegraServlet {
    private static final long serialVersionUID = 1L;
    private static final int LIMITE = 1000;
    private final MensagemDAO dao = new MensagemDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = usuarioId(request);
        try {
            List<Contato> contatos = dao.listarContatos(id, perfil(request));
            request.setAttribute("contatos", contatos);
            Contato escolhido = contatos.isEmpty() ? null : contatos.get(0);
            String pedido = request.getParameter("com");
            if (pedido != null) {
                for (Contato contato : contatos) {
                    if (pedido.equals(String.valueOf(contato.getId()))) {
                        escolhido = contato;
                    }
                }
            }
            if (escolhido != null) {
                request.setAttribute("contato", escolhido);
                request.setAttribute("conversa", dao.conversa(id, escolhido.getId()));
            }
        } catch (SQLException e) {
            throw new ServletException("Não foi possível carregar as mensagens.", e);
        }
        exibir(request, response, "mensagens", "Mensagens", "mensagens");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!csrfOk(request, response)) {
            return;
        }
        long contatoId = 0;
        try {
            contatoId = numero(request, "para");
            String texto = request.getParameter("mensagem") == null ? "" : request.getParameter("mensagem").trim();
            if (texto.isEmpty() || texto.length() > LIMITE) {
                throw new IllegalArgumentException("Escreva uma mensagem de até " + LIMITE + " caracteres.");
            }
            if (!dao.podeConversar(usuarioId(request), perfil(request), contatoId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            dao.enviar(usuarioId(request), contatoId, texto);
        } catch (IllegalArgumentException e) {
            erro(request, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Não foi possível enviar a mensagem.", e);
        }
        irPara(request, response, "/mensagens" + (contatoId > 0 ? "?com=" + contatoId : ""));
    }
}
