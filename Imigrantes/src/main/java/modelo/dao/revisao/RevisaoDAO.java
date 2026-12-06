package modelo.dao.revisao;

import java.sql.SQLException;
import java.util.List;

import modelo.entidade.dominio.ItemRevisao;

/** Fluxo RASCUNHO -> EM_REVISAO -> PUBLICADA (ou volta a RASCUNHO com comentário) e ARQUIVADA. */
public interface RevisaoDAO {
    List<ItemRevisao> listarMeus(long autorId) throws SQLException;

    List<ItemRevisao> listarFila(long revisorId) throws SQLException;

    boolean ehAutor(String tipo, long id, long usuarioId) throws SQLException;

    String statusAtual(String tipo, long id) throws SQLException;

    void definirAutorInicial(String tipo, long id, long autorId) throws SQLException;

    void alinharStatus(String tipo, long id) throws SQLException;

    void validarEncontro(long aulaId, String horarioId, String vagas, long responsavelId) throws SQLException;

    void enviarParaRevisao(String tipo, long id, long autorId) throws SQLException;

    void aprovar(String tipo, long id, long revisorId) throws SQLException;

    void solicitarAjustes(String tipo, long id, long revisorId, String comentario) throws SQLException;

    void arquivar(String tipo, long id, long usuarioId) throws SQLException;

    void reabrir(String tipo, long id, long autorId) throws SQLException;
}
