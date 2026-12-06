package controle.seguranca;

/** Um link do menu lateral. */
public class ItemMenu {
    private final String chave;
    private final String rotulo;
    private final String caminho;
    private final String icone;

    public ItemMenu(String chave, String rotulo, String caminho, String icone) {
        this.chave = chave;
        this.rotulo = rotulo;
        this.caminho = caminho;
        this.icone = icone;
    }

    public String getChave() { return chave; }
    public String getRotulo() { return rotulo; }
    public String getCaminho() { return caminho; }
    public String getIcone() { return icone; }
}
