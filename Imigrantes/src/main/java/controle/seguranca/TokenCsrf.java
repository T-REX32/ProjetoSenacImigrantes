package controle.seguranca;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/** Token simples contra CSRF: fica na sessão e é conferido em todo POST das telas novas. */
public final class TokenCsrf {
    private static final String CHAVE = "integraCsrf";

    private TokenCsrf() {
    }

    public static String obter(HttpSession sessao) {
        Object atual = sessao.getAttribute(CHAVE);
        if (atual == null) {
            atual = UUID.randomUUID().toString();
            sessao.setAttribute(CHAVE, atual);
        }
        return atual.toString();
    }

    public static boolean valido(HttpServletRequest request) {
        HttpSession sessao = request.getSession(false);
        String enviado = request.getParameter("csrf");
        if (sessao == null || enviado == null || sessao.getAttribute(CHAVE) == null) {
            return false;
        }
        byte[] esperado = sessao.getAttribute(CHAVE).toString().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(esperado, enviado.getBytes(StandardCharsets.UTF_8));
    }
}
