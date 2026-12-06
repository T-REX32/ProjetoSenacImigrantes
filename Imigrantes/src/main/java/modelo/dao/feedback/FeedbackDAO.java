package modelo.dao.feedback;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import modelo.entidade.dominio.FeedbackAula;

/** Feedback por aula: identificado para o professor responsável e só de quem teve presença confirmada. */
public interface FeedbackDAO {
    /** Aulas com presença confirmada ainda sem feedback do imigrante (id -> título). */
    Map<Long, String> aulasPendentes(long imigranteId) throws SQLException;

    List<FeedbackAula> doImigrante(long imigranteId) throws SQLException;

    List<FeedbackAula> recebidos(long professorId) throws SQLException;

    void enviar(long imigranteId, long aulaId, int nota, String comentario) throws SQLException;
}
