package modelo.entidade.dominio;

/** Pessoa com quem o usuário pode conversar no chat. */
public class Contato {
    private final long id;
    private final String nome;
    private final int naoLidas;

    public Contato(long id, String nome, int naoLidas) {
        this.id = id;
        this.nome = nome;
        this.naoLidas = naoLidas;
    }

    public long getId() { return id; }
    public String getNome() { return nome; }
    public int getNaoLidas() { return naoLidas; }
}
