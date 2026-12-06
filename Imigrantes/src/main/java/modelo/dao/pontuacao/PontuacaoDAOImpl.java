package modelo.dao.pontuacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import modelo.entidade.dominio.ResumoPontuacao;
import modelo.entidade.dominio.ResumoPontuacao.Evento;
import modelo.entidade.dominio.ResumoPontuacao.Rank;
import modelo.entidade.dominio.ResumoPontuacao.Selo;
import modelo.factory.conexao.ConexaoFactory;

/**
 * Regras de pontuação (sempre derivadas do banco, sem coluna de saldo):
 * - presença confirmada: 10 pontos por aula distinta;
 * - trilha concluída: 10 pontos x número de aulas da trilha (cada inscrição conclui uma única vez);
 * - selo: 25 pontos de bônus, uma única vez; o bônus conta para o rank, mas não para liberar outros selos.
 */
public class PontuacaoDAOImpl implements PontuacaoDAO {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final ConexaoFactory fabrica = new ConexaoFactory();

    private static class Bruto {
        final LocalDate data;
        final long ordem;
        final String categoria;
        final Evento evento;

        Bruto(LocalDate data, long ordem, String categoria, Evento evento) {
            this.data = data;
            this.ordem = ordem;
            this.categoria = categoria;
            this.evento = evento;
        }
    }

    @Override
    public ResumoPontuacao calcular(long imigranteId) throws SQLException {
        List<Bruto> brutos = new ArrayList<>();
        try (Connection conexao = fabrica.getConexao()) {
            String presencas = "SELECT a.id, a.titulo, a.categoria, MIN(p.data) AS quando "
                    + "FROM app_presenca p JOIN app_aula a ON a.id = p.aula_id "
                    + "WHERE p.imigrante_id = ? AND p.presente = TRUE "
                    + "GROUP BY a.id, a.titulo, a.categoria";
            try (PreparedStatement ps = conexao.prepareStatement(presencas)) {
                ps.setLong(1, imigranteId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LocalDate quando = LocalDate.parse(rs.getString("quando").substring(0, 10));
                        Evento evento = new Evento("Aula", rs.getString("titulo"), quando.format(FORMATO),
                                ResumoPontuacao.PONTOS_PRESENCA);
                        brutos.add(new Bruto(quando, rs.getLong("id"), rs.getString("categoria"), evento));
                    }
                }
            }
            String trilhas = "SELECT t.id, t.titulo, t.categoria, pr.total_aulas, "
                    + "COALESCE(c.data_emissao, i.data_inscricao) AS quando "
                    + "FROM app_inscricao i JOIN app_trilha t ON t.id = i.trilha_id "
                    + "JOIN app_progresso pr ON pr.inscricao_id = i.id "
                    + "LEFT JOIN app_certificado c ON c.inscricao_id = i.id "
                    + "WHERE i.imigrante_id = ? AND i.status = 'CONCLUIDA'";
            try (PreparedStatement ps = conexao.prepareStatement(trilhas)) {
                ps.setLong(1, imigranteId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String data = rs.getString("quando");
                        LocalDate quando = data == null ? LocalDate.now() : LocalDate.parse(data.substring(0, 10));
                        int pontos = ResumoPontuacao.PONTOS_POR_AULA_DA_TRILHA * rs.getInt("total_aulas");
                        Evento evento = new Evento("Trilha", rs.getString("titulo"), quando.format(FORMATO), pontos);
                        brutos.add(new Bruto(quando, 1000000L + rs.getLong("id"), rs.getString("categoria"), evento));
                    }
                }
            }
        }
        Collections.sort(brutos, new Comparator<Bruto>() {
            @Override
            public int compare(Bruto a, Bruto b) {
                int porData = a.data.compareTo(b.data);
                return porData != 0 ? porData : Long.compare(a.ordem, b.ordem);
            }
        });

        List<Selo> selos = new ArrayList<>();
        selos.add(new Selo("PORTUGUES", "Vozes que conectam", "Português", 20));
        selos.add(new Selo("MATEMATICA", "Tudo faz sentido", "Matemática base", 50));
        selos.add(new Selo("INGLES", "Além das fronteiras", "Inglês", 50));
        Map<String, Selo> porArea = new HashMap<>();
        for (Selo selo : selos) {
            porArea.put(selo.getArea(), selo);
        }

        int total = 0;
        List<Evento> eventos = new ArrayList<>();
        for (Bruto bruto : brutos) {
            total += bruto.evento.getPontos();
            Selo selo = bruto.categoria == null ? null : porArea.get(bruto.categoria);
            if (selo != null) {
                selo.setPontosArea(selo.getPontosArea() + bruto.evento.getPontos());
                if (!selo.isConquistado() && selo.getPontosArea() >= selo.getAlvo()) {
                    selo.setConquistado(true);
                    bruto.evento.setBonus(ResumoPontuacao.BONUS_SELO);
                    total += ResumoPontuacao.BONUS_SELO;
                }
            }
            eventos.add(bruto.evento);
        }
        Collections.reverse(eventos);

        ResumoPontuacao resumo = new ResumoPontuacao();
        resumo.setPontos(total);
        Rank atual = ResumoPontuacao.RANKS.get(0);
        Rank proximo = ResumoPontuacao.RANKS.get(1);
        for (int i = 0; i < ResumoPontuacao.RANKS.size(); i++) {
            if (total >= ResumoPontuacao.RANKS.get(i).getMinimo()) {
                atual = ResumoPontuacao.RANKS.get(i);
                proximo = i + 1 < ResumoPontuacao.RANKS.size() ? ResumoPontuacao.RANKS.get(i + 1) : null;
            }
        }
        resumo.setAtual(atual);
        resumo.setProximo(proximo);
        resumo.setEventos(eventos);
        resumo.setSelos(selos);
        return resumo;
    }
}
