package modelo.dao.encontro;

import java.sql.SQLException;
import java.util.List;

import modelo.entidade.dominio.AulaPresencial;

/** Aulas presenciais: listagem, inscrição com controle de vagas e confirmação de presença. */
public interface EncontroDAO {
    /** Próximas aulas publicadas; imigranteId = 0 quando quem consulta não é imigrante. */
    List<AulaPresencial> listarPublicadas(long imigranteId) throws SQLException;

    /** Aulas presenciais pelas quais o professor é responsável, com os inscritos. */
    List<AulaPresencial> listarDoProfessor(long professorId) throws SQLException;

    void inscrever(long imigranteId, long aulaId) throws SQLException;

    void cancelarInscricao(long imigranteId, long aulaId) throws SQLException;

    void confirmarPresenca(long professorId, long aulaId, long imigranteId) throws SQLException;
}
