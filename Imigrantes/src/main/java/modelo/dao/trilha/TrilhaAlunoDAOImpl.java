package modelo.dao.trilha;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import modelo.factory.conexao.ConexaoFactory;

public class TrilhaAlunoDAOImpl implements TrilhaAlunoDAO {
    private final ConexaoFactory fabrica = new ConexaoFactory();

    @Override
    public List<Map<String, Object>> minhasTrilhas(long imigranteId) throws SQLException {
        String sql = "SELECT i.id AS inscricao_id, i.status, t.id AS trilha_id, t.titulo, t.descricao, "
                + "COALESCE(p.aulas_concluidas, 0) AS concluidas, COALESCE(p.total_aulas, 0) AS total, "
                + "COALESCE(p.percentual, 0) AS percentual FROM app_inscricao i "
                + "JOIN app_trilha t ON t.id = i.trilha_id LEFT JOIN app_progresso p ON p.inscricao_id = i.id "
                + "WHERE i.imigrante_id = ? AND i.status <> 'CANCELADA' ORDER BY i.id DESC";
        List<Map<String, Object>> lista = new ArrayList<>();
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, imigranteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> linha = new LinkedHashMap<>();
                    linha.put("inscricaoId", rs.getLong("inscricao_id"));
                    linha.put("status", rs.getString("status"));
                    linha.put("trilhaId", rs.getLong("trilha_id"));
                    linha.put("titulo", rs.getString("titulo"));
                    linha.put("descricao", rs.getString("descricao"));
                    linha.put("concluidas", rs.getInt("concluidas"));
                    linha.put("total", rs.getInt("total"));
                    linha.put("percentual", Math.round(rs.getDouble("percentual")));
                    lista.add(linha);
                }
            }
        }
        return lista;
    }

    @Override
    public List<Map<String, Object>> aulasDaTrilha(long imigranteId, long trilhaId) throws SQLException {
        String sql = "SELECT a.id, a.titulo, a.conteudo, a.duracao_minutos, a.vagas_total, a.horario_id, "
                + "(a.horario_id IS NOT NULL AND a.vagas_total > 0) AS presencial, "
                + "DATE_FORMAT(h.data, '%d/%m/%Y') AS data, "
                + "TIME_FORMAT(h.hora_inicio, '%H:%i') AS hora_inicio, "
                + "TIME_FORMAT(h.hora_fim, '%H:%i') AS hora_fim, s.nome AS local_nome, s.endereco, "
                + "(SELECT COUNT(*) FROM app_inscricao_aula ia WHERE ia.aula_id = a.id) AS inscritos, "
                + "EXISTS (SELECT 1 FROM app_aula_concluida c JOIN app_progresso p ON p.id = c.progresso_id "
                + "JOIN app_inscricao i ON i.id = p.inscricao_id "
                + "WHERE c.aula_id = a.id AND i.imigrante_id = ? AND i.trilha_id = a.trilha_id) AS concluida "
                + "FROM app_aula a LEFT JOIN app_horario h ON h.id = a.horario_id "
                + "LEFT JOIN app_sala s ON s.id = h.sala_id "
                + "WHERE a.trilha_id = ? AND a.disponivel = TRUE ORDER BY a.id";
        List<Map<String, Object>> lista = new ArrayList<>();
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, imigranteId);
            ps.setLong(2, trilhaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> linha = new LinkedHashMap<>();
                    linha.put("id", rs.getLong("id"));
                    linha.put("titulo", rs.getString("titulo"));
                    linha.put("descricao", rs.getString("conteudo"));
                    linha.put("duracao", rs.getInt("duracao_minutos"));
                    linha.put("presencial", rs.getBoolean("presencial"));
                    linha.put("data", rs.getString("data"));
                    linha.put("horaInicio", rs.getString("hora_inicio"));
                    linha.put("horaFim", rs.getString("hora_fim"));
                    linha.put("local", rs.getString("local_nome"));
                    linha.put("endereco", rs.getString("endereco"));
                    linha.put("vagas", rs.getInt("vagas_total"));
                    linha.put("inscritos", rs.getInt("inscritos"));
                    linha.put("vagasLivres", Math.max(0, rs.getInt("vagas_total") - rs.getInt("inscritos")));
                    linha.put("concluida", rs.getBoolean("concluida"));
                    lista.add(linha);
                }
            }
        }
        return lista;
    }

    @Override
    public List<Map<String, Object>> trilhasDisponiveis(long imigranteId) throws SQLException {
        String sql = "SELECT t.id, t.titulo, t.descricao, t.carga_horaria_minutos FROM app_trilha t "
                + "WHERE t.publicada = TRUE AND NOT EXISTS (SELECT 1 FROM app_inscricao i "
                + "WHERE i.trilha_id = t.id AND i.imigrante_id = ?) ORDER BY t.titulo";
        List<Map<String, Object>> lista = new ArrayList<>();
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, imigranteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> linha = new LinkedHashMap<>();
                    linha.put("id", rs.getLong("id"));
                    linha.put("titulo", rs.getString("titulo"));
                    linha.put("descricao", rs.getString("descricao"));
                    linha.put("horas", rs.getInt("carga_horaria_minutos") / 60);
                    lista.add(linha);
                }
            }
        }
        for (Map<String, Object> trilha : lista) {
            long trilhaId = ((Number) trilha.get("id")).longValue();
            trilha.put("aulas", aulasDaTrilha(imigranteId, trilhaId));
        }
        return lista;
    }
}
