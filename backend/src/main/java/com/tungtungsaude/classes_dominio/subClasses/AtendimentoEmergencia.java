package main.java.com.tungtungsaude.classes_dominio.subClasses;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import main.java.com.tungtungsaude.classes_dominio.Enum.Prioridade;
import main.java.com.tungtungsaude.classes_dominio.Enum.SituacaoConsulta;
import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;
import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.Enum.Especialidade;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.AtendimentoIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIncompativelException;
import java.time.LocalDateTime;
@Entity
@DiscriminatorValue("EMERGENCIA")
public class AtendimentoEmergencia extends Consulta{
    @Enumerated(EnumType.STRING)
    private Prioridade prioridade;

    public AtendimentoEmergencia(LocalDateTime dataConsulta,String motivo,ProfissionalSaude profissional,
        Paciente paciente,Especialidade especialidade,Prioridade prioridade){
        super(dataConsulta, motivo, profissional, paciente, especialidade);
        this.prioridade = prioridade;
    }

    public boolean isAguardandoAvaliacao() {
        return getStatus() == SituacaoConsulta.AGENDADA
                || getStatus() == SituacaoConsulta.CONFIRMADA;
    }

    public boolean isEmAtendimento() {
        return getStatus() == SituacaoConsulta.EM_ATENDIMENTO;
    }

    public boolean isConcluido() {
        return getStatus() == SituacaoConsulta.CONCLUIDA;
    }

    public void assignarProfissional(ProfissionalSaude profissional) throws AtendimentoIndisponivelException, ProfissionalIncompativelException{
        if(profissional.VerificarDisponibilidade()){
            if(profissional.getEspecialidades().contains(this.getEspecialidade())){
                this.setProfissional(profissional);
                profissional.setDisponibilidade(false);
            }
            else{
                throw new ProfissionalIncompativelException("Esse profissional não possui a especialidade necessaria");
            }
        }
        else{
            throw new AtendimentoIndisponivelException ("Profissional não disponível");
        }
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }
    public void setPrioridade(Prioridade prioridade) {
        this.prioridade = prioridade;
    }
}
