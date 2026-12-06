package modelo.dao.pontuacao;

import java.sql.SQLException;

import modelo.entidade.dominio.ResumoPontuacao;

public interface PontuacaoDAO {
    /** Calcula pontos, rank e selos do imigrante a partir de presenças e trilhas concluídas. */
    ResumoPontuacao calcular(long imigranteId) throws SQLException;
}
