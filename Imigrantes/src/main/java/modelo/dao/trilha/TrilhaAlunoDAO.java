package modelo.dao.trilha;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Consultas de leitura para a tela "Minha trilha" do imigrante. */
public interface TrilhaAlunoDAO {
    /** Inscrições do imigrante com progresso. */
    List<Map<String, Object>> minhasTrilhas(long imigranteId) throws SQLException;

    /** Aulas disponíveis da trilha, marcando as concluídas pelo imigrante. */
    List<Map<String, Object>> aulasDaTrilha(long imigranteId, long trilhaId) throws SQLException;

    /** Trilhas publicadas em que o imigrante ainda não está inscrito. */
    List<Map<String, Object>> trilhasDisponiveis(long imigranteId) throws SQLException;
}
