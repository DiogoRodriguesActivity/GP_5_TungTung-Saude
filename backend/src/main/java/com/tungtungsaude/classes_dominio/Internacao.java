package main.java.com.tungtungsaude.classes_dominio;

import java.util.Date;
import java.time.LocalDate;

import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;

public class Internacao {
    private String idConsulta;
    private String idQuarto;
    private Date horario;
    private Date dataEntrada;
    private LocalDate altaPrevista;
    private Date altaEfetiva;
    private String observacoes;
    private Paciente paciente;
    private ProfissionalSaude profissional;
    private Quarto quarto;

    public Internacao(String idConsulta, String idQuarto, Date horario, Date dataEntrada, LocalDate altaPrevista,
        Date altaEfetiva, String observacoes
    ){
        this.idConsulta = idConsulta;
        this.idQuarto = idQuarto;
        this.horario = horario;
        this.dataEntrada = dataEntrada;
        this.altaEfetiva = altaEfetiva;
        this.altaPrevista = altaPrevista;
        this.observacoes = observacoes;
    }

    public Internacao(Paciente paciente, ProfissionalSaude profissional, Quarto quarto, Date dataEntrada, LocalDate altaPrevista, String observacoes) {
        if (paciente == null || profissional == null || quarto == null) {
            throw new IllegalArgumentException("Paciente, profissional e quarto não podem ser nulos");
        }
        if (!quarto.VerificarDisponibilidade()) {
            throw new IllegalStateException("Quarto " + quarto.getNumero() + " não está disponível");
        }
        this.paciente = paciente;
        this.profissional = profissional;
        this.quarto = quarto;
        this.idQuarto = quarto.getNumero();
        this.dataEntrada = dataEntrada;
        this.altaPrevista = altaPrevista;
        this.observacoes = observacoes;
        quarto.assignarPacientes(1);
    }

    public void darAlta(Date altaEfetiva) {
        this.altaEfetiva = altaEfetiva;
        if (quarto != null) {
            quarto.liberarPacientes(1);
        }
    }

    public String buscarObservacao(){
        return getObservacoes();
    }

    public Paciente getPaciente() {
        return paciente;
    }
    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }
    public ProfissionalSaude getProfissional() {
        return profissional;
    }
    public void setProfissional(ProfissionalSaude profissional) {
        this.profissional = profissional;
    }
    public Quarto getQuarto() {
        return quarto;
    }
    public void setQuarto(Quarto quarto) {
        this.quarto = quarto;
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
