package modelo.entidade.dominio;

import java.util.ArrayList;
import java.util.List;

/** Trilha ou aula dentro do fluxo RASCUNHO -> EM_REVISAO -> PUBLICADA / ARQUIVADA. */
public class ItemRevisao {
    public static class Historico {
        private final String decisao;
        private final String usuario;
        private final String comentario;
        private final String quando;

        public Historico(String decisao, String usuario, String comentario, String quando) {
            this.decisao = decisao;
            this.usuario = usuario;
            this.comentario = comentario;
            this.quando = quando;
        }

        public String getDecisao() { return decisao; }
        public String getUsuario() { return usuario; }
        public String getComentario() { return comentario; }
        public String getQuando() { return quando; }
    }

    private String tipo;
    private long id;
    private String titulo;
    private String status;
    private String autor;
    private String comentario;
    private boolean meu;
    private List<Historico> historico = new ArrayList<>();

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public boolean isMeu() { return meu; }
    public void setMeu(boolean meu) { this.meu = meu; }
    public List<Historico> getHistorico() { return historico; }
    public String getTipoRotulo() { return "TRILHA".equals(tipo) ? "Trilha" : "Aula"; }
    public String getModulo() { return "TRILHA".equals(tipo) ? "trilhas" : "aulas"; }
}
