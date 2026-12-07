package modelo.entidade.dominio;

/** Feedback de um imigrante sobre uma aula (identificado para o professor responsável). */
public class FeedbackAula {
    private final long aulaId;
    private final String aulaTitulo;
    private final String imigrante;
    private final Integer nota;
    private final String comentario;
    private final String data;

    public FeedbackAula(long aulaId, String aulaTitulo, String imigrante, Integer nota, String comentario, String data) {
        this.aulaId = aulaId;
        this.aulaTitulo = aulaTitulo;
        this.imigrante = imigrante;
        this.nota = nota;
        this.comentario = comentario;
        this.data = data;
    }

    public long getAulaId() { return aulaId; }
    public String getAulaTitulo() { return aulaTitulo; }
    public String getImigrante() { return imigrante; }
    public Integer getNota() { return nota; }
    public String getComentario() { return comentario; }
    public String getData() { return data; }
}
