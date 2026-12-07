package modelo.dao.feedback;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import modelo.entidade.dominio.FeedbackAula;
import modelo.factory.conexao.ConexaoFactory;

public class FeedbackDAOImpl implements FeedbackDAO {
    private final ConexaoFactory fabrica = new ConexaoFactory();

    @Override
    public Map<Long, String> aulasPendentes(long imigranteId) throws SQLException {
        Map<Long, String> aulas = new LinkedHashMap<>();
        String sql = "SELECT a.id, a.titulo FROM app_aula a WHERE EXISTS (SELECT 1 FROM app_presenca p "
                + "WHERE p.aula_id = a.id AND p.imigrante_id = ? AND p.presente = TRUE) "
                + "AND NOT EXISTS (SELECT 1 FROM app_feedback_aula f WHERE f.aula_id = a.id AND f.imigrante_id = ?) "
                + "ORDER BY a.titulo";
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, imigranteId);
            ps.setLong(2, imigranteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    aulas.put(rs.getLong("id"), rs.getString("titulo"));
                }
            }
        }
        return aulas;
    }

    @Override
    public List<FeedbackAula> doImigrante(long imigranteId) throws SQLException {
        String sql = "SELECT f.aula_id, a.titulo, u.nome, f.nota, f.comentario, "
                + "DATE_FORMAT(f.enviado_em, '%d/%m/%Y') AS quando FROM app_feedback_aula f "
                + "JOIN app_aula a ON a.id = f.aula_id JOIN app_usuario u ON u.id = f.imigrante_id "
                + "WHERE f.imigrante_id = ? ORDER BY f.id DESC";
        return consultar(sql, imigranteId);
    }

    @Override
    public List<FeedbackAula> recebidos(long professorId) throws SQLException {
        String sql = "SELECT f.aula_id, a.titulo, u.nome, f.nota, f.comentario, "
                + "DATE_FORMAT(f.enviado_em, '%d/%m/%Y') AS quando FROM app_feedback_aula f "
                + "JOIN app_aula a ON a.id = f.aula_id LEFT JOIN app_trilha t ON t.id = a.trilha_id "
                + "JOIN app_usuario u ON u.id = f.imigrante_id "
                + "WHERE COALESCE(t.autor_usuario_id, a.autor_usuario_id) = ? ORDER BY f.id DESC";
        return consultar(sql, professorId);
    }

    private List<FeedbackAula> consultar(String sql, long parametro) throws SQLException {
        List<FeedbackAula> lista = new ArrayList<>();
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int nota = rs.getInt("nota");
                    boolean notaNula = rs.wasNull();
                    lista.add(new FeedbackAula(rs.getLong("aula_id"), rs.getString("titulo"), rs.getString("nome"),
                            notaNula ? null : Integer.valueOf(nota), rs.getString("comentario"), rs.getString("quando")));
                }
            }
        }
        return lista;
    }

    @Override
    public void enviar(long imigranteId, long aulaId, int nota, String comentario) throws SQLException {
        if (nota < 1 || nota > 5) {
            throw new IllegalArgumentException("A nota deve estar entre 1 e 5.");
        }
        String texto = comentario == null ? null : comentario.trim();
        if (texto != null && texto.length() > 1000) {
            throw new IllegalArgumentException("O comentário pode ter no máximo 1000 caracteres.");
        }
        if (texto != null && texto.isEmpty()) {
            texto = null;
        }
        try (Connection conexao = fabrica.getConexao()) {
            try (PreparedStatement ps = conexao.prepareStatement(
                    "SELECT 1 FROM app_presenca WHERE aula_id = ? AND imigrante_id = ? AND presente = TRUE LIMIT 1")) {
                ps.setLong(1, aulaId);
                ps.setLong(2, imigranteId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Só é possível avaliar aulas em que sua presença foi confirmada.");
                    }
                }
            }
            try (PreparedStatement ps = conexao.prepareStatement(
                    "INSERT INTO app_feedback_aula (aula_id, imigrante_id, nota, comentario) VALUES (?, ?, ?, ?)")) {
                ps.setLong(1, aulaId);
                ps.setLong(2, imigranteId);
                ps.setInt(3, nota);
                ps.setString(4, texto);
                ps.executeUpdate();
            } catch (java.sql.SQLIntegrityConstraintViolationException e) {
                throw new IllegalArgumentException("Você já enviou feedback para esta aula.");
            }
        }
    }
}
