package modelo.entidade.dominio;

public class Mensagem {
    private final long id;
    private final String conteudo;
    private final String enviadaEm;
    private final boolean minha;

    public Mensagem(long id, String conteudo, String enviadaEm, boolean minha) {
        this.id = id;
        this.conteudo = conteudo;
        this.enviadaEm = enviadaEm;
        this.minha = minha;
    }

    public long getId() { return id; }
    public String getConteudo() { return conteudo; }
    public String getEnviadaEm() { return enviadaEm; }
    public boolean isMinha() { return minha; }
}
