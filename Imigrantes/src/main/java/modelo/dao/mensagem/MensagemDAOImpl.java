package modelo.dao.mensagem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import controle.seguranca.PermissaoUsuario;
import modelo.entidade.dominio.Contato;
import modelo.entidade.dominio.Mensagem;
import modelo.factory.conexao.ConexaoFactory;

public class MensagemDAOImpl implements MensagemDAO {
    private final ConexaoFactory fabrica = new ConexaoFactory();

    /** Pares (professor responsável, imigrante) que podem conversar. O representante fica fora, por decisão do grupo. */
    private static final String PARES = "(SELECT t.autor_usuario_id AS professor_id, i.imigrante_id AS imigrante_id "
            + "FROM app_inscricao i JOIN app_trilha t ON t.id = i.trilha_id WHERE t.autor_usuario_id IS NOT NULL "
            + "UNION "
            + "SELECT COALESCE(t.autor_usuario_id, a.autor_usuario_id) AS professor_id, ia.imigrante_id AS imigrante_id "
            + "FROM app_inscricao_aula ia JOIN app_aula a ON a.id = ia.aula_id "
            + "LEFT JOIN app_trilha t ON t.id = a.trilha_id WHERE COALESCE(t.autor_usuario_id, a.autor_usuario_id) IS NOT NULL) p ";

    @Override
    public List<Contato> listarContatos(long usuarioId, String perfil) throws SQLException {
        List<Contato> contatos = new ArrayList<>();
        String colunaContato;
        String colunaUsuario;
        if ("IMIGRANTE".equals(perfil)) {
            colunaContato = "p.professor_id";
            colunaUsuario = "p.imigrante_id";
        } else if (PermissaoUsuario.ehProfessor(perfil)) {
            colunaContato = "p.imigrante_id";
            colunaUsuario = "p.professor_id";
        } else {
            return contatos;
        }
        String sql = "SELECT u.id, u.nome, (SELECT COUNT(*) FROM app_mensagem m WHERE m.remetente_id = u.id "
                + "AND m.destinatario_id = ? AND m.lida_em IS NULL) AS nao_lidas FROM " + PARES
                + "JOIN app_usuario u ON u.id = " + colunaContato
                + " WHERE " + colunaUsuario + " = ? AND u.status = 'ATIVO' ORDER BY u.nome";
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            ps.setLong(2, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    contatos.add(new Contato(rs.getLong("id"), rs.getString("nome"), rs.getInt("nao_lidas")));
                }
            }
        }
        return contatos;
    }

    @Override
    public boolean podeConversar(long usuarioId, String perfil, long contatoId) throws SQLException {
        long imigrante;
        long professor;
        if ("IMIGRANTE".equals(perfil)) {
            imigrante = usuarioId;
            professor = contatoId;
        } else if (PermissaoUsuario.ehProfessor(perfil)) {
            imigrante = contatoId;
            professor = usuarioId;
        } else {
            return false;
        }
        String sql = "SELECT 1 FROM " + PARES + "WHERE p.professor_id = ? AND p.imigrante_id = ? LIMIT 1";
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, professor);
            ps.setLong(2, imigrante);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public List<Mensagem> conversa(long usuarioId, long contatoId) throws SQLException {
        List<Mensagem> mensagens = new ArrayList<>();
        String sql = "SELECT id, remetente_id, conteudo, DATE_FORMAT(enviada_em, '%d/%m/%Y %H:%i') AS quando "
                + "FROM app_mensagem WHERE (remetente_id = ? AND destinatario_id = ?) "
                + "OR (remetente_id = ? AND destinatario_id = ?) ORDER BY id DESC LIMIT 200";
        try (Connection conexao = fabrica.getConexao()) {
            try (PreparedStatement ps = conexao.prepareStatement(sql)) {
                ps.setLong(1, usuarioId);
                ps.setLong(2, contatoId);
                ps.setLong(3, contatoId);
                ps.setLong(4, usuarioId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        mensagens.add(new Mensagem(rs.getLong("id"), rs.getString("conteudo"),
                                rs.getString("quando"), rs.getLong("remetente_id") == usuarioId));
                    }
                }
            }
            try (PreparedStatement ps = conexao.prepareStatement(
                    "UPDATE app_mensagem SET lida_em = NOW() WHERE remetente_id = ? AND destinatario_id = ? "
                            + "AND lida_em IS NULL")) {
                ps.setLong(1, contatoId);
                ps.setLong(2, usuarioId);
                ps.executeUpdate();
            }
        }
        Collections.reverse(mensagens);
        return mensagens;
    }

    @Override
    public void enviar(long remetenteId, long destinatarioId, String conteudo) throws SQLException {
        try (Connection conexao = fabrica.getConexao();
             PreparedStatement ps = conexao.prepareStatement(
                     "INSERT INTO app_mensagem (remetente_id, destinatario_id, conteudo) VALUES (?, ?, ?)")) {
            ps.setLong(1, remetenteId);
            ps.setLong(2, destinatarioId);
            ps.setString(3, conteudo);
            ps.executeUpdate();
        }
    }

    @Override
    public int totalNaoLidas(long usuarioId) throws SQLException {
        try (Connection conexao = fabrica.getConexao();
             PreparedStatement ps = conexao.prepareStatement(
                     "SELECT COUNT(*) FROM app_mensagem WHERE destinatario_id = ? AND lida_em IS NULL")) {
            ps.setLong(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
