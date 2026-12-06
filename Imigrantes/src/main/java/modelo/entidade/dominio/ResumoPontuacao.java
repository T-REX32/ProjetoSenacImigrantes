package modelo.entidade.dominio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Resultado da pontuação de um imigrante. Sempre calculado no servidor, nunca informado pelo navegador. */
public class ResumoPontuacao {
    public static final int PONTOS_PRESENCA = 10;
    public static final int PONTOS_POR_AULA_DA_TRILHA = 10;
    public static final int BONUS_SELO = 25;

    public static final List<Rank> RANKS = Arrays.asList(
            new Rank(1, "Primeiros Passos", 0), new Rank(2, "Novos Caminhos", 50),
            new Rank(3, "Explorador de Horizontes", 120), new Rank(4, "Criador de Laços", 220),
            new Rank(5, "Novas Raízes", 350), new Rank(6, "Construtor de Pontes", 500),
            new Rank(7, "Cidadão do Mundo", 750), new Rank(8, "Guia de Jornadas", 1000),
            new Rank(9, "Embaixador de Culturas", 1500), new Rank(10, "Legado sem Fronteiras", 2200));

    public static class Rank {
        private final int nivel;
        private final String nome;
        private final int minimo;

        public Rank(int nivel, String nome, int minimo) {
            this.nivel = nivel;
            this.nome = nome;
            this.minimo = minimo;
        }

        public int getNivel() { return nivel; }
        public String getNome() { return nome; }
        public int getMinimo() { return minimo; }
    }

    public static class Evento {
        private final String tipo;
        private final String titulo;
        private final String quando;
        private final int pontos;
        private int bonus;

        public Evento(String tipo, String titulo, String quando, int pontos) {
            this.tipo = tipo;
            this.titulo = titulo;
            this.quando = quando;
            this.pontos = pontos;
        }

        public String getTipo() { return tipo; }
        public String getTitulo() { return titulo; }
        public String getQuando() { return quando; }
        public int getPontos() { return pontos; }
        public int getBonus() { return bonus; }
        public void setBonus(int bonus) { this.bonus = bonus; }
        public int getTotal() { return pontos + bonus; }
    }

    public static class Selo {
        private final String area;
        private final String titulo;
        private final String materia;
        private final int alvo;
        private int pontosArea;
        private boolean conquistado;

        public Selo(String area, String titulo, String materia, int alvo) {
            this.area = area;
            this.titulo = titulo;
            this.materia = materia;
            this.alvo = alvo;
        }

        public String getArea() { return area; }
        public String getTitulo() { return titulo; }
        public String getMateria() { return materia; }
        public int getAlvo() { return alvo; }
        public int getPontosArea() { return pontosArea; }
        public void setPontosArea(int pontosArea) { this.pontosArea = pontosArea; }
        public boolean isConquistado() { return conquistado; }
        public void setConquistado(boolean conquistado) { this.conquistado = conquistado; }
        public int getFalta() { return Math.max(0, alvo - pontosArea); }
        public int getPercentual() { return Math.min(100, alvo == 0 ? 0 : pontosArea * 100 / alvo); }
    }

    private int pontos;
    private Rank atual = RANKS.get(0);
    private Rank proximo = RANKS.get(1);
    private List<Evento> eventos = new ArrayList<>();
    private List<Selo> selos = new ArrayList<>();

    public int getPontos() { return pontos; }
    public void setPontos(int pontos) { this.pontos = pontos; }
    public Rank getAtual() { return atual; }
    public void setAtual(Rank atual) { this.atual = atual; }
    public Rank getProximo() { return proximo; }
    public void setProximo(Rank proximo) { this.proximo = proximo; }
    public List<Evento> getEventos() { return eventos; }
    public void setEventos(List<Evento> eventos) { this.eventos = eventos; }
    public List<Selo> getSelos() { return selos; }
    public void setSelos(List<Selo> selos) { this.selos = selos; }
    public int getTotalRanks() { return RANKS.size(); }
    public List<Rank> getTodosRanks() { return RANKS; }

    public int getSelosConquistados() {
        int total = 0;
        for (Selo selo : selos) {
            if (selo.isConquistado()) {
                total++;
            }
        }
        return total;
    }

    public int getFaltaParaProximo() {
        return proximo == null ? 0 : Math.max(0, proximo.getMinimo() - pontos);
    }

    public int getPercentualRank() {
        if (proximo == null) {
            return 100;
        }
        int faixa = proximo.getMinimo() - atual.getMinimo();
        return faixa <= 0 ? 100 : Math.min(100, (pontos - atual.getMinimo()) * 100 / faixa);
    }
}
