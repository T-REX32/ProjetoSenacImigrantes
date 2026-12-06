package modelo.dao.mensagem;

import java.sql.SQLException;
import java.util.List;

import modelo.entidade.dominio.Contato;
import modelo.entidade.dominio.Mensagem;

/** Chat entre imigrante e o professor responsável pelas trilhas/aulas em que ele está inscrito. */
public interface MensagemDAO {
    List<Contato> listarContatos(long usuarioId, String perfil) throws SQLException;

    boolean podeConversar(long usuarioId, String perfil, long contatoId) throws SQLException;

    List<Mensagem> conversa(long usuarioId, long contatoId) throws SQLException;

    void enviar(long remetenteId, long destinatarioId, String conteudo) throws SQLException;

    int totalNaoLidas(long usuarioId) throws SQLException;
}
