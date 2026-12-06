package modelo.dao.revisao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import modelo.entidade.dominio.ItemRevisao;
import modelo.factory.conexao.ConexaoFactory;

public class RevisaoDAOImpl implements RevisaoDAO {
    private final ConexaoFactory fabrica = new ConexaoFactory();

    private static class Linha {
        String status;
        boolean semAutor;
        long autor;
    }

    private String tabela(String tipo) {
        if ("TRILHA".equals(tipo)) {
            return "app_trilha";
        }
        if ("AULA".equals(tipo)) {
            return "app_aula";
        }
        throw new IllegalArgumentException("Tipo de conteúdo inválido.");
    }

    private String sinalizador(String tipo) {
        tabela(tipo);
        return "TRILHA".equals(tipo) ? "publicada" : "disponivel";
    }

    @Override
    public List<ItemRevisao> listarMeus(long autorId) throws SQLException {
        List<ItemRevisao> itens = new ArrayList<>();
        try (Connection conexao = fabrica.getConexao()) {
            for (String tipo : new String[] {"TRILHA", "AULA"}) {
                String sql = "SELECT id, titulo, estado, comentario_revisao FROM " + tabela(tipo)
                        + " WHERE autor_usuario_id = ? ORDER BY id DESC";
                try (PreparedStatement ps = conexao.prepareStatement(sql)) {
                    ps.setLong(1, autorId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            ItemRevisao item = new ItemRevisao();
                            item.setTipo(tipo);
                            item.setId(rs.getLong("id"));
                            item.setTitulo(rs.getString("titulo"));
                            item.setStatus(rs.getString("estado"));
                            item.setComentario(rs.getString("comentario_revisao"));
                            item.setMeu(true);
                            itens.add(item);
                        }
                    }
                }
            }
            for (ItemRevisao item : itens) {
                carregarHistorico(conexao, item);
            }
        }
        return itens;
    }

    @Override
    public List<ItemRevisao> listarFila(long revisorId) throws SQLException {
        List<ItemRevisao> itens = new ArrayList<>();
        try (Connection conexao = fabrica.getConexao()) {
            for (String tipo : new String[] {"TRILHA", "AULA"}) {
                String sql = "SELECT x.id, x.titulo, x.estado, x.comentario_revisao, u.nome AS autor FROM "
                        + tabela(tipo) + " x LEFT JOIN app_usuario u ON u.id = x.autor_usuario_id "
                        + "WHERE x.estado = 'EM_REVISAO' AND (x.autor_usuario_id IS NULL OR x.autor_usuario_id <> ?) ORDER BY x.id";
                try (PreparedStatement ps = conexao.prepareStatement(sql)) {
                    ps.setLong(1, revisorId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            ItemRevisao item = new ItemRevisao();
                            item.setTipo(tipo);
                            item.setId(rs.getLong("id"));
                            item.setTitulo(rs.getString("titulo"));
                            item.setStatus(rs.getString("estado"));
                            item.setAutor(rs.getString("autor"));
                            item.setComentario(rs.getString("comentario_revisao"));
                            itens.add(item);
                        }
                    }
                }
            }
            for (ItemRevisao item : itens) {
                carregarHistorico(conexao, item);
            }
        }
        return itens;
    }

    private void carregarHistorico(Connection conexao, ItemRevisao item) throws SQLException {
        String sql = "SELECT h.decisao, u.nome, h.comentario, DATE_FORMAT(h.criado_em, '%d/%m/%Y %H:%i') AS quando "
                + "FROM app_revisao_historico h JOIN app_usuario u ON u.id = h.usuario_id "
                + "WHERE h.tipo = ? AND h.conteudo_id = ? ORDER BY h.id DESC";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, item.getTipo());
            ps.setLong(2, item.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    item.getHistorico().add(new ItemRevisao.Historico(rs.getString("decisao"),
                            rs.getString("nome"), rs.getString("comentario"), rs.getString("quando")));
                }
            }
        }
    }

    @Override
    public boolean ehAutor(String tipo, long id, long usuarioId) throws SQLException {
        String sql = "SELECT 1 FROM " + tabela(tipo) + " WHERE id = ? AND autor_usuario_id = ?";
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public String statusAtual(String tipo, long id) throws SQLException {
        String sql = "SELECT estado FROM " + tabela(tipo) + " WHERE id = ?";
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    @Override
    public void definirAutorInicial(String tipo, long id, long autorId) throws SQLException {
        String sql = "UPDATE " + tabela(tipo) + " SET autor_usuario_id = ?, estado = 'RASCUNHO', "
                + sinalizador(tipo) + " = FALSE WHERE id = ? AND autor_usuario_id IS NULL";
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, autorId);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void alinharStatus(String tipo, long id) throws SQLException {
        String flag = sinalizador(tipo);
        String sql = "UPDATE " + tabela(tipo) + " SET estado = CASE WHEN " + flag + " = TRUE THEN 'PUBLICADA' "
                + "WHEN estado = 'PUBLICADA' THEN 'RASCUNHO' ELSE estado END WHERE id = ?";
        try (Connection conexao = fabrica.getConexao(); PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void validarEncontro(long aulaId, String horarioId, String vagas, long responsavelId)
            throws SQLException {
        boolean semHorario = horarioId == null || horarioId.trim().isEmpty();
        boolean semVagas = vagas == null || vagas.trim().isEmpty() || "0".equals(vagas.trim());
        if (semHorario && semVagas) {
            return;
        }
        if (semHorario || semVagas) {
            throw new IllegalArgumentException(
                    "Para uma aula presencial, informe o horário e as vagas (ou deixe os dois em branco).");
        }
        long horario;
        int quantidade;
        try {
            horario = Long.parseLong(horarioId.trim());
            quantidade = Integer.parseInt(vagas.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Horário ou vagas inválidos.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("As vagas devem ser maiores que zero.");
        }
        try (Connection conexao = fabrica.getConexao()) {
            int capacidade;
            try (PreparedStatement ps = conexao.prepareStatement(
                    "SELECT s.capacidade FROM app_horario h JOIN app_sala s ON s.id = h.sala_id WHERE h.id = ?")) {
                ps.setLong(1, horario);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Selecione um horário já cadastrado.");
                    }
                    capacidade = rs.getInt(1);
                }
            }
            if (quantidade > capacidade) {
                throw new IllegalArgumentException(
                        "As vagas não podem passar da capacidade da sala (" + capacidade + ").");
            }
            String conflito = "SELECT COUNT(*) FROM app_aula a "
                    + "JOIN app_horario h2 ON h2.id = a.horario_id JOIN app_horario h1 ON h1.id = ? "
                    + "WHERE a.id <> ? AND a.estado <> 'ARQUIVADA' AND h2.data = h1.data "
                    + "AND h2.hora_inicio < h1.hora_fim AND h2.hora_fim > h1.hora_inicio "
                    + "AND (h2.sala_id = h1.sala_id OR a.autor_usuario_id = ?)";
            try (PreparedStatement ps = conexao.prepareStatement(conflito)) {
                ps.setLong(1, horario);
                ps.setLong(2, aulaId);
                ps.setLong(3, responsavelId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        throw new IllegalArgumentException(
                                "Já existe uma aula nesse horário na mesma sala ou com o mesmo professor.");
                    }
                }
            }
        }
    }

    private Linha travar(Connection conexao, String tipo, long id) throws SQLException {
        String sql = "SELECT estado, autor_usuario_id FROM " + tabela(tipo) + " WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Conteúdo não encontrado.");
                }
                Linha linha = new Linha();
                linha.status = rs.getString("estado");
                linha.autor = rs.getLong("autor_usuario_id");
                linha.semAutor = rs.wasNull();
                return linha;
            }
        }
    }

    private boolean ehFormado(Connection conexao, long usuarioId) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement(
                "SELECT 1 FROM app_professor_formado f JOIN app_usuario u ON u.id = f.usuario_id "
                        + "WHERE f.usuario_id = ? AND u.status = 'ATIVO'")) {
            ps.setLong(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void registrar(Connection conexao, String tipo, long id, String decisao, long usuarioId,
            String comentario) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement(
                "INSERT INTO app_revisao_historico (tipo, conteudo_id, decisao, usuario_id, comentario) "
                        + "VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, tipo);
            ps.setLong(2, id);
            ps.setString(3, decisao);
            ps.setLong(4, usuarioId);
            ps.setString(5, comentario);
            ps.executeUpdate();
        }
    }

    private void executar(Connection conexao, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            ps.executeUpdate();
        }
    }

    /** Executa uma transição de estado de forma atômica (com bloqueio da linha). */
    private interface Transicao {
        void aplicar(Connection conexao, Linha linha) throws SQLException;
    }

    private void transacao(String tipo, long id, Transicao transicao) throws SQLException {
        try (Connection conexao = fabrica.getConexao()) {
            boolean auto = conexao.getAutoCommit();
            conexao.setAutoCommit(false);
            try {
                transicao.aplicar(conexao, travar(conexao, tipo, id));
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
    public void enviarParaRevisao(final String tipo, final long id, final long autorId) throws SQLException {
        transacao(tipo, id, new Transicao() {
            @Override
            public void aplicar(Connection conexao, Linha linha) throws SQLException {
                if (linha.semAutor || linha.autor != autorId) {
                    throw new IllegalArgumentException("Somente o autor pode enviar o conteúdo para revisão.");
                }
                if (!"RASCUNHO".equals(linha.status)) {
                    throw new IllegalArgumentException("Só é possível enviar para revisão um conteúdo em rascunho.");
                }
                executar(conexao, "UPDATE " + tabela(tipo) + " SET estado = 'EM_REVISAO', "
                        + sinalizador(tipo) + " = FALSE WHERE id = ?", id);
                registrar(conexao, tipo, id, "ENVIADA", autorId, null);
            }
        });
    }

    @Override
    public void aprovar(final String tipo, final long id, final long revisorId) throws SQLException {
        transacao(tipo, id, new Transicao() {
            @Override
            public void aplicar(Connection conexao, Linha linha) throws SQLException {
                exigirRevisor(conexao, linha, revisorId);
                executar(conexao, "UPDATE " + tabela(tipo) + " SET estado = 'PUBLICADA', "
                        + sinalizador(tipo) + " = TRUE, revisor_id = ?, revisada_em = NOW(), "
                        + "comentario_revisao = NULL WHERE id = ?", revisorId, id);
                registrar(conexao, tipo, id, "APROVADA", revisorId, null);
            }
        });
    }

    @Override
    public void solicitarAjustes(final String tipo, final long id, final long revisorId, String comentario)
            throws SQLException {
        final String texto = comentario == null ? "" : comentario.trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Explique no comentário o que precisa ser ajustado.");
        }
        if (texto.length() > 2000) {
            throw new IllegalArgumentException("O comentário pode ter no máximo 2000 caracteres.");
        }
        transacao(tipo, id, new Transicao() {
            @Override
            public void aplicar(Connection conexao, Linha linha) throws SQLException {
                exigirRevisor(conexao, linha, revisorId);
                executar(conexao, "UPDATE " + tabela(tipo) + " SET estado = 'RASCUNHO', "
                        + sinalizador(tipo) + " = FALSE, revisor_id = ?, revisada_em = NOW(), "
                        + "comentario_revisao = ? WHERE id = ?", revisorId, texto, id);
                registrar(conexao, tipo, id, "AJUSTES", revisorId, texto);
            }
        });
    }

    private void exigirRevisor(Connection conexao, Linha linha, long revisorId) throws SQLException {
        if (!"EM_REVISAO".equals(linha.status)) {
            throw new IllegalArgumentException("Este conteúdo não está aguardando revisão.");
        }
        if (!ehFormado(conexao, revisorId)) {
            throw new IllegalArgumentException("Somente professor formado revisa conteúdo.");
        }
        if (!linha.semAutor && linha.autor == revisorId) {
            throw new IllegalArgumentException("Você não pode revisar o seu próprio conteúdo.");
        }
    }

    @Override
    public void arquivar(final String tipo, final long id, final long usuarioId) throws SQLException {
        transacao(tipo, id, new Transicao() {
            @Override
            public void aplicar(Connection conexao, Linha linha) throws SQLException {
                boolean autor = !linha.semAutor && linha.autor == usuarioId;
                if (!autor && !ehFormado(conexao, usuarioId)) {
                    throw new IllegalArgumentException("Sem permissão para arquivar este conteúdo.");
                }
                if ("ARQUIVADA".equals(linha.status)) {
                    throw new IllegalArgumentException("Este conteúdo já está arquivado.");
                }
                executar(conexao, "UPDATE " + tabela(tipo) + " SET estado = 'ARQUIVADA', "
                        + sinalizador(tipo) + " = FALSE WHERE id = ?", id);
                registrar(conexao, tipo, id, "ARQUIVADA", usuarioId, null);
            }
        });
    }

    @Override
    public void reabrir(final String tipo, final long id, final long autorId) throws SQLException {
        transacao(tipo, id, new Transicao() {
            @Override
            public void aplicar(Connection conexao, Linha linha) throws SQLException {
                if (linha.semAutor || linha.autor != autorId) {
                    throw new IllegalArgumentException("Somente o autor pode reabrir o conteúdo.");
                }
                if (!"PUBLICADA".equals(linha.status) && !"ARQUIVADA".equals(linha.status)) {
                    throw new IllegalArgumentException("Só é possível reabrir conteúdo publicado ou arquivado.");
                }
                executar(conexao, "UPDATE " + tabela(tipo) + " SET estado = 'RASCUNHO', "
                        + sinalizador(tipo) + " = FALSE WHERE id = ?", id);
                registrar(conexao, tipo, id, "REABERTA", autorId, null);
            }
        });
    }
}
