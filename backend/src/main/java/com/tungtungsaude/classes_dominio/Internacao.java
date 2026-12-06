package main.java.com.tungtungsaude.classes_dominio;

import java.util.Date;
import java.time.LocalDate;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;

@Entity
@Table(name = "internacoes")
public class Internacao {
    @Id
    private String idInternacao;
    private String idPaciente;
    private String idConsulta;
    private String idQuarto;
    private Date horario;
    private Date dataEntrada;
    private LocalDate altaPrevista;
    private Date altaEfetiva;
    private String observacoes;
    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;
    @ManyToOne
    @JoinColumn(name = "profissional_id")
    private ProfissionalSaude profissional;
    @ManyToOne
    @JoinColumn(name = "quarto_id")
    private Quarto quarto;

    protected Internacao() {
        this.idInternacao = UUID.randomUUID().toString();
    }

    public Internacao(String idConsulta, String idQuarto, Date horario, Date dataEntrada, LocalDate altaPrevista,
        Date altaEfetiva, String observacoes
    ) {
        this.idInternacao = UUID.randomUUID().toString();
        this.idConsulta = idConsulta;
        this.idQuarto = idQuarto;
        this.horario = horario;
        this.dataEntrada = dataEntrada;
        this.altaEfetiva = altaEfetiva;
        this.altaPrevista = altaPrevista;
        this.observacoes = observacoes;
    }

    public Internacao(Paciente paciente, ProfissionalSaude profissional, Quarto quarto, Date dataEntrada, LocalDate altaPrevista, String observacoes) {
        this.idInternacao = UUID.randomUUID().toString();
        if (paciente == null || profissional == null || quarto == null) {
            throw new IllegalArgumentException("Paciente, profissional e quarto não podem ser nulos");
        }
        if (!quarto.VerificarDisponibilidade()) {
            throw new IllegalStateException("Quarto " + quarto.getNumero() + " não está disponível");
        }
        this.paciente = paciente;
        this.idPaciente = paciente.getIdPaciente();
        this.profissional = profissional;
        this.quarto = quarto;
        this.idQuarto = quarto.getNumero();
        this.dataEntrada = dataEntrada;
        this.altaPrevista = altaPrevista;
        this.observacoes = observacoes;
        quarto.assignarPacientes(1);
    }

    public Internacao(String idPaciente, String idConsulta, String idQuarto, LocalDate altaPrevista,
        String observacoes
    ) {
        Date agora = new Date();
        this.idInternacao = UUID.randomUUID().toString();
        this.idPaciente = idPaciente;
        this.idConsulta = idConsulta;
        this.idQuarto = idQuarto;
        this.horario = agora;
        this.dataEntrada = agora;
        this.altaPrevista = altaPrevista;
        this.altaEfetiva = null;
        this.observacoes = observacoes;
    }

    public void darAlta(Date altaEfetiva) {
        this.altaEfetiva = altaEfetiva;
        if (quarto != null) {
            quarto.liberarPacientes(1);
        }
    }

    public void registrarAlta() {
        if (altaEfetiva != null) {
            throw new IllegalStateException("Essa internação já recebeu alta");
        }
        this.altaEfetiva = new Date();
    }

    public boolean estaAtiva() {
        return altaEfetiva == null;
    }

    public String getIdInternacao() {
        return idInternacao;
    }
    public void setIdInternacao(String idInternacao) {
        this.idInternacao = idInternacao;
    }
    public String buscarObservacao() {
        return getObservacoes();
    }

    public String getIdPaciente() {
        return idPaciente;
    }
    public void setIdPaciente(String idPaciente) {
        this.idPaciente = idPaciente;
    }

    public Paciente getPaciente() {
        return paciente;
    }
    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
        if (paciente != null && paciente.getIdPaciente() != null) {
            this.idPaciente = paciente.getIdPaciente();
        }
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
