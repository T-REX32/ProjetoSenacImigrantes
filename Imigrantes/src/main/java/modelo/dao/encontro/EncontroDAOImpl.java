package modelo.dao.encontro;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import modelo.entidade.dominio.AulaPresencial;
import modelo.factory.conexao.ConexaoFactory;

public class EncontroDAOImpl implements EncontroDAO {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMM", new Locale("pt", "BR"));
    private final ConexaoFactory fabrica = new ConexaoFactory();

    private static final String BASE = "SELECT a.id, a.titulo, a.categoria, a.vagas_total, "
            + "CAST(h.data AS CHAR) AS data_txt, CAST(h.hora_inicio AS CHAR) AS inicio_txt, "
            + "CAST(h.hora_fim AS CHAR) AS fim_txt, s.nome AS sala, s.endereco, u.nome AS professor, "
            + "(TIMESTAMP(h.data, h.hora_inicio) <= NOW()) AS iniciou, "
            + "(SELECT COUNT(*) FROM app_inscricao_aula x WHERE x.aula_id = a.id) AS ocupadas, "
            + "(SELECT COUNT(*) FROM app_inscricao_aula y WHERE y.aula_id = a.id AND y.imigrante_id = ?) AS inscrito "
            + "FROM app_aula a JOIN app_horario h ON h.id = a.horario_id JOIN app_sala s ON s.id = h.sala_id "
            + "LEFT JOIN app_trilha t ON t.id = a.trilha_id "
            + "LEFT JOIN app_usuario u ON u.id = COALESCE(t.autor_usuario_id, a.autor_usuario_id) ";

    static String rotuloCategoria(String categoria) {
        if (categoria == null) {
            return "Geral";
        }
        switch (categoria) {
            case "PORTUGUES": return "Português";
            case "MATEMATICA": return "Matemática";
            case "INGLES": return "Inglês";
            case "TRABALHO_RENDA": return "Trabalho e renda";
            default: return "Geral";
        }
    }

    private AulaPresencial mapear(ResultSet rs) throws SQLException {
        AulaPresencial aula = new AulaPresencial();
        aula.setId(rs.getLong("id"));
        aula.setTitulo(rs.getString("titulo"));
        aula.setCategoria(rs.getString("categoria") == null ? "OUTRA" : rs.getString("categoria"));
        aula.setCategoriaRotulo(rotuloCategoria(rs.getString("categoria")));
        aula.setProfessor(rs.getString("professor"));
        LocalDate data = LocalDate.parse(rs.getString("data_txt").substring(0, 10));
        LocalTime inicio = LocalTime.parse(rs.getString("inicio_txt").substring(0, 8));
        LocalTime fim = LocalTime.parse(rs.getString("fim_txt").substring(0, 8));
        aula.setDia(String.valueOf(data.getDayOfMonth()));
        aula.setMes(data.format(MES).replace(".", ""));
        aula.setData(data.format(DATA));
        aula.setHorario(inicio.format(HORA) + " – " + fim.format(HORA));
        aula.setLocal(rs.getString("sala") + " · " + rs.getString("endereco"));
        aula.setVagas(rs.getInt("vagas_total"));
        aula.setOcupadas(rs.getInt("ocupadas"));
        aula.setInscrito(rs.getInt("inscrito") > 0);
        aula.setEncontroRealizado(rs.getBoolean("iniciou"));
        return aula;
    }

    @Override
    public List<AulaPresencial> listarPublicadas(long imigranteId) throws SQLException {
        String sql = BASE + "WHERE a.estado = 'PUBLICADA' AND a.vagas_total > 0 "
                + "AND (a.trilha_id IS NULL OR t.publicada = TRUE) AND h.data >= CURDATE() "
                + "ORDER BY h.data, h.hora_inicio";
        List<AulaPresencial> aulas = new ArrayList<>();
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, imigranteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    aulas.add(mapear(rs));
                }
            }
        }
        return aulas;
    }

    @Override
    public List<AulaPresencial> listarDoProfessor(long professorId) throws SQLException {
        String sql = BASE + "WHERE COALESCE(t.autor_usuario_id, a.autor_usuario_id) = ? AND a.vagas_total > 0 "
                + "AND a.estado <> 'ARQUIVADA' ORDER BY h.data DESC, h.hora_inicio DESC";
        String inscritos = "SELECT ia.imigrante_id, u.nome, (SELECT COUNT(*) FROM app_presenca p "
                + "WHERE p.aula_id = ia.aula_id AND p.imigrante_id = ia.imigrante_id AND p.presente = TRUE) AS pres "
                + "FROM app_inscricao_aula ia JOIN app_usuario u ON u.id = ia.imigrante_id "
                + "WHERE ia.aula_id = ? ORDER BY u.nome";
        List<AulaPresencial> aulas = new ArrayList<>();
        try (Connection conexao = fabrica.getConexao()) {
            try (PreparedStatement ps = conexao.prepareStatement(sql)) {
                ps.setLong(1, 0);
                ps.setLong(2, professorId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        aulas.add(mapear(rs));
                    }
                }
            }
            for (AulaPresencial aula : aulas) {
                try (PreparedStatement ps = conexao.prepareStatement(inscritos)) {
                    ps.setLong(1, aula.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            aula.getParticipantes().add(new AulaPresencial.Participante(
                                    rs.getLong("imigrante_id"), rs.getString("nome"), rs.getInt("pres") > 0));
                        }
                    }
                }
            }
        }
        return aulas;
    }

    @Override
    public void inscrever(long imigranteId, long aulaId) throws SQLException {
        try (Connection conexao = fabrica.getConexao()) {
            boolean auto = conexao.getAutoCommit();
            conexao.setAutoCommit(false);
            try {
                int vagas;
                boolean iniciou;
                String travar = "SELECT a.vagas_total, (TIMESTAMP(h.data, h.hora_inicio) <= NOW()) AS iniciou "
                        + "FROM app_aula a JOIN app_horario h ON h.id = a.horario_id "
                        + "LEFT JOIN app_trilha t ON t.id = a.trilha_id "
                        + "WHERE a.id = ? AND a.estado = 'PUBLICADA' AND a.vagas_total > 0 "
                        + "AND (a.trilha_id IS NULL OR t.publicada = TRUE) FOR UPDATE OF a";
                try (PreparedStatement ps = conexao.prepareStatement(travar)) {
                    ps.setLong(1, aulaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Esta aula não está disponível para inscrição.");
                        }
                        vagas = rs.getInt("vagas_total");
                        iniciou = rs.getBoolean("iniciou");
                    }
                }
                if (iniciou) {
                    throw new IllegalArgumentException("Esta aula já começou.");
                }
                try (PreparedStatement ps = conexao.prepareStatement(
                        "SELECT 1 FROM app_inscricao_aula WHERE aula_id = ? AND imigrante_id = ?")) {
                    ps.setLong(1, aulaId);
                    ps.setLong(2, imigranteId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new IllegalArgumentException("Você já está inscrito nesta aula.");
                        }
                    }
                }
                try (PreparedStatement ps = conexao.prepareStatement(
                        "SELECT COUNT(*) FROM app_inscricao_aula WHERE aula_id = ?")) {
                    ps.setLong(1, aulaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) >= vagas) {
                            throw new IllegalArgumentException("Não há mais vagas nesta aula.");
                        }
                    }
                }
                try (PreparedStatement ps = conexao.prepareStatement(
                        "INSERT INTO app_inscricao_aula (aula_id, imigrante_id) VALUES (?, ?)")) {
                    ps.setLong(1, aulaId);
                    ps.setLong(2, imigranteId);
                    ps.executeUpdate();
                }
                conexao.commit();
            } catch (SQLException | RuntimeException e) {
                conexao.rollback();
                throw e;
            } finally {
                conexao.setAutoCommit(auto);
            }
        }
    }

    @Override
    public void cancelarInscricao(long imigranteId, long aulaId) throws SQLException {
        String sql = "DELETE ia FROM app_inscricao_aula ia JOIN app_aula a ON a.id = ia.aula_id "
                + "JOIN app_horario h ON h.id = a.horario_id "
                + "WHERE ia.aula_id = ? AND ia.imigrante_id = ? AND TIMESTAMP(h.data, h.hora_inicio) > NOW()";
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, aulaId);
            ps.setLong(2, imigranteId);
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "Não foi possível cancelar: você não está inscrito ou a aula já começou.");
            }
        }
    }

    @Override
    public void confirmarPresenca(long professorId, long aulaId, long imigranteId) throws SQLException {
        try (Connection conexao = fabrica.getConexao()) {
            String dados = "SELECT CAST(h.data AS CHAR) AS data_txt, COALESCE(t.autor_usuario_id, a.autor_usuario_id) AS resp, "
                    + "(TIMESTAMP(h.data, h.hora_inicio) <= NOW()) AS iniciou "
                    + "FROM app_aula a JOIN app_horario h ON h.id = a.horario_id "
                    + "LEFT JOIN app_trilha t ON t.id = a.trilha_id WHERE a.id = ?";
            LocalDate data;
            try (PreparedStatement ps = conexao.prepareStatement(dados)) {
                ps.setLong(1, aulaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Aula não encontrada.");
                    }
                    long responsavel = rs.getLong("resp");
                    if (rs.wasNull() || responsavel != professorId) {
                        throw new IllegalArgumentException("Somente o professor responsável confirma presença.");
                    }
                    if (!rs.getBoolean("iniciou")) {
                        throw new IllegalArgumentException("A presença só pode ser confirmada depois que a aula começar.");
                    }
                    data = LocalDate.parse(rs.getString("data_txt").substring(0, 10));
                }
            }
            try (PreparedStatement ps = conexao.prepareStatement(
                    "SELECT 1 FROM app_inscricao_aula WHERE aula_id = ? AND imigrante_id = ?")) {
                ps.setLong(1, aulaId);
                ps.setLong(2, imigranteId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Este imigrante não está inscrito na aula.");
                    }
                }
            }
            try (PreparedStatement ps = conexao.prepareStatement(
                    "INSERT INTO app_presenca (aula_id, imigrante_id, data, presente) VALUES (?, ?, ?, TRUE) "
                            + "ON DUPLICATE KEY UPDATE presente = TRUE")) {
                ps.setLong(1, aulaId);
                ps.setLong(2, imigranteId);
                ps.setDate(3, Date.valueOf(data));
                ps.executeUpdate();
            }
        }
    }
}
