package main.java.com.tungtungsaude.classes_dominio.subClasses;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

import main.java.com.tungtungsaude.classes_dominio.Enum.Especialidade;
import main.java.com.tungtungsaude.classes_dominio.SalaCirurgica;
import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import main.java.com.tungtungsaude.classes_dominio.Enum.StatusCirurgico;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIncompativelException;
import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;
import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.AtendimentoIndisponivelException;
@Entity
@DiscriminatorValue("CIRURGICO")
public class ProcedimentoCirurgico extends Consulta {
    @Enumerated(EnumType.STRING)
    private Especialidade tipoCirurgico;
    private String observacaoPreCirurgia;
    private String observacaoPosCirurgia;
    private LocalDateTime horarioPrevisto;
    private LocalDateTime horarioEfetivo;
    private LocalDateTime horarioFim;
    @Enumerated(EnumType.STRING)
    private StatusCirurgico statusCirurgico;

    @ManyToOne
    @JoinColumn(name = "sala_cirurgica_id")
    private SalaCirurgica salaCirurgica;

    public ProcedimentoCirurgico(LocalDateTime dataConsulta, String motivo, ProfissionalSaude profissional, Paciente paciente, Especialidade especialidade, Especialidade tipoCirurgico, String observacaoPreCirurgia, LocalDateTime horarioPrevisto, StatusCirurgico status){
        super(dataConsulta, motivo, profissional, paciente, especialidade);
        this.tipoCirurgico = tipoCirurgico;
        this.observacaoPreCirurgia = observacaoPreCirurgia;
        this.horarioPrevisto = horarioPrevisto;
        this.statusCirurgico = status == null ? StatusCirurgico.AGENDADO : status;
    }

    public ProcedimentoCirurgico(LocalDateTime dataConsulta, String motivo, ProfissionalSaude profissional, Paciente paciente, Especialidade especialidade, String observacaoPreCirurgia, LocalDateTime horarioPrevisto, StatusCirurgico status){
        this(dataConsulta, motivo, profissional, paciente, especialidade, especialidade, observacaoPreCirurgia, horarioPrevisto, status);
    }

    private void validarTransicaoCirurgica(StatusCirurgico novo) {
        if (novo == null) {
            throw new IllegalArgumentException("Novo status cirúrgico não pode ser nulo");
        }
        if (statusCirurgico == null || statusCirurgico == novo) {
            return;
        }
        boolean permitido;
        switch (statusCirurgico) {
            case AGENDADO:
                permitido = novo == StatusCirurgico.EM_ANDAMENTO || novo == StatusCirurgico.CANCELADO;
                break;
            case EM_ANDAMENTO:
                permitido = novo == StatusCirurgico.CONCLUIDO || novo == StatusCirurgico.CANCELADO;
                break;
            case CONCLUIDO:
            case CANCELADO:
            default:
                permitido = false;
                break;
        }
        if (!permitido) {
            throw new IllegalStateException("Transição cirúrgica inválida de " + statusCirurgico + " para " + novo);
        }
    }

    public void iniciar() {
        validarTransicaoCirurgica(StatusCirurgico.EM_ANDAMENTO);
        statusCirurgico = StatusCirurgico.EM_ANDAMENTO;
        horarioEfetivo = LocalDateTime.now();
        if (getStatus() != main.java.com.tungtungsaude.classes_dominio.Enum.SituacaoConsulta.EM_ATENDIMENTO) {
            super.iniciar();
        }
        System.out.println("Procedimento iniciado");
    }

    public void concluir(String observacaoPosCirurgia) {
        if (statusCirurgico != StatusCirurgico.EM_ANDAMENTO) {
            throw new IllegalStateException("Não é permitido registrar um procedimento como concluído se ele não tiver sido iniciado");
        }
        this.observacaoPosCirurgia = observacaoPosCirurgia;
        horarioFim = LocalDateTime.now();
        statusCirurgico = StatusCirurgico.CONCLUIDO;
        super.realizarConsulta();
        System.out.println("Procedimento concluído");
    }

    @Override
    public void realizarConsulta() {
        concluir(this.observacaoPosCirurgia);
    }

    public void cancelarProcedimento() {
        if (statusCirurgico == StatusCirurgico.CONCLUIDO) {
            throw new IllegalStateException("Procedimento concluído não pode ser cancelado");
        }
        validarTransicaoCirurgica(StatusCirurgico.CANCELADO);
        statusCirurgico = StatusCirurgico.CANCELADO;
        if (!isFinalizada()) {
            super.cancelar();
        }
        System.out.println("Procedimento cancelado");
    }

    public Especialidade getTipoCirurgico() {
        return tipoCirurgico;
    }

    public void setTipoCirurgico(Especialidade tipoCirurgico) {
        this.tipoCirurgico = tipoCirurgico;
    }

    public String getObservacaoPreCirurgia() {
        return observacaoPreCirurgia;
    }

    public void setObservacaoPreCirurgia(String observacaoPreCirurgia) {
        this.observacaoPreCirurgia = observacaoPreCirurgia;
    }

    public String getObservacaoPosCirurgia() {
        return observacaoPosCirurgia;
    }

    public void setObservacaoPosCirurgia(String observacaoPosCirurgia) {
        this.observacaoPosCirurgia = observacaoPosCirurgia;
    }

    public LocalDateTime getHorarioPrevisto() {
        return horarioPrevisto;
    }

    public void setHorarioPrevisto(LocalDateTime horarioPrevisto) {
        this.horarioPrevisto = horarioPrevisto;
    }

    public LocalDateTime getHorarioEfetivo() {
        return horarioEfetivo;
    }

    public void setHorarioEfetivo(LocalDateTime horarioEfetivo) {
        this.horarioEfetivo = horarioEfetivo;
    }

    public LocalDateTime getHorarioFim() {
        return horarioFim;
    }

    public void setHorarioFim(LocalDateTime horarioFim) {
        this.horarioFim = horarioFim;
    }

    public StatusCirurgico getStatusCirurgico() {
        return this.statusCirurgico;
    }

    public void setStatusCirurgico(StatusCirurgico status) {
        validarTransicaoCirurgica(status);
        this.statusCirurgico = status;
    }

    public SalaCirurgica getSalaCirurgica() {
        return salaCirurgica;
    }

    public void setSalaCirurgica(SalaCirurgica salaCirurgica) {
        this.salaCirurgica = salaCirurgica;
    }

    @Override
    public void assignarProfissional(ProfissionalSaude profissional) throws AtendimentoIndisponivelException, ProfissionalIncompativelException{
        if(profissional.getDisponibilidade()){
            if(profissional instanceof Cirurgiao){
                this.setProfissional(profissional);
                profissional.setDisponibilidade(false);
                System.out.println("Profissional adicionado com sucesso");
            }
            else{
                throw new ProfissionalIncompativelException("Esse profissional não é um cirurgião");
            }
        }
        else{
            throw new AtendimentoIndisponivelException("Esse profissional não está disponível");
        }
    }
}
