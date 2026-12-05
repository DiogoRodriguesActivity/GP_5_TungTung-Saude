package classes_dominio;

import java.util.Date;
import java.time.LocalDate;

public class Internacao {
    private String idPaciente;
    private String idConsulta;
    private String idQuarto;
    private Date horario;
    private Date dataEntrada;
    private LocalDate altaPrevista;
    private Date altaEfetiva;
    private String observacoes;

    public Internacao(String idPaciente, String idConsulta, String idQuarto, LocalDate altaPrevista,
        String observacoes
    ){
        Date agora = new Date();
        this.idPaciente = idPaciente;
        this.idConsulta = idConsulta;
        this.idQuarto = idQuarto;
        this.horario = agora;
        this.dataEntrada = agora;
        this.altaPrevista = altaPrevista;
        this.altaEfetiva = null;
        this.observacoes = observacoes;
    }

    public void registrarAlta(){
        if(altaEfetiva != null){
            throw new IllegalStateException("Essa internação já recebeu alta");
        }
        this.altaEfetiva = new Date();
    }

    public boolean estaAtiva(){
        return altaEfetiva == null;
    }

    public String buscarObservacao(){
        return getObservacoes();
    }

    public String getIdPaciente() {
        return idPaciente;
    }
    public void setIdPaciente(String idPaciente) {
        this.idPaciente = idPaciente;
    }
    public String getIdConsulta() {
        return idConsulta;
    }
    public void setIdConsulta(String idConsulta) {
        this.idConsulta = idConsulta;
    }
    public String getIdQuarto() {
        return idQuarto;
    }
    public void setIdQuarto(String idQuarto) {
        this.idQuarto = idQuarto;
    }
    public Date getHorario() {
        return horario;
    }
    public void setHorario(Date horario) {
        this.horario = horario;
    }
    public Date getDataEntrada() {
        return dataEntrada;
    }
    public void setDataEntrada(Date dataEntrada) {
        this.dataEntrada = dataEntrada;
    }
    public LocalDate getAltaPrevista() {
        return altaPrevista;
    }
    public void setAltaPrevista(LocalDate altaPrevista) {
        this.altaPrevista = altaPrevista;
    }
    public Date getAltaEfetiva() {
        return altaEfetiva;
    }
    public void setAltaEfetiva(Date altaEfetiva) {
        this.altaEfetiva = altaEfetiva;
    }
    public String getObservacoes() {
        return observacoes;
    }
    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

}