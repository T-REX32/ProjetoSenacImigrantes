package modelo.entidade.dominio;

import java.util.ArrayList;
import java.util.List;

/** Aula com encontro presencial (sala, data/hora e vagas), usada nas telas novas. */
public class AulaPresencial {
    public static class Participante {
        private final long imigranteId;
        private final String nome;
        private final boolean presente;

        public Participante(long imigranteId, String nome, boolean presente) {
            this.imigranteId = imigranteId;
            this.nome = nome;
            this.presente = presente;
        }

        public long getImigranteId() { return imigranteId; }
        public String getNome() { return nome; }
        public boolean isPresente() { return presente; }
    }

    private long id;
    private String titulo;
    private String categoria;
    private String categoriaRotulo;
    private String professor;
    private String dia;
    private String mes;
    private String data;
    private String horario;
    private String local;
    private int vagas;
    private int ocupadas;
    private boolean inscrito;
    private boolean presenteConfirmada;
    private boolean encontroRealizado;
    private List<Participante> participantes = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getCategoriaRotulo() { return categoriaRotulo; }
    public void setCategoriaRotulo(String categoriaRotulo) { this.categoriaRotulo = categoriaRotulo; }
    public String getProfessor() { return professor; }
    public void setProfessor(String professor) { this.professor = professor; }
    public String getDia() { return dia; }
    public void setDia(String dia) { this.dia = dia; }
    public String getMes() { return mes; }
    public void setMes(String mes) { this.mes = mes; }
    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }
    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }
    public int getVagas() { return vagas; }
    public void setVagas(int vagas) { this.vagas = vagas; }
    public int getOcupadas() { return ocupadas; }
    public void setOcupadas(int ocupadas) { this.ocupadas = ocupadas; }
    public boolean isInscrito() { return inscrito; }
    public void setInscrito(boolean inscrito) { this.inscrito = inscrito; }
    public boolean isPresenteConfirmada() { return presenteConfirmada; }
    public void setPresenteConfirmada(boolean presenteConfirmada) { this.presenteConfirmada = presenteConfirmada; }
    public boolean isEncontroRealizado() { return encontroRealizado; }
    public void setEncontroRealizado(boolean encontroRealizado) { this.encontroRealizado = encontroRealizado; }
    public List<Participante> getParticipantes() { return participantes; }
    public int getVagasLivres() { return Math.max(0, vagas - ocupadas); }
}
