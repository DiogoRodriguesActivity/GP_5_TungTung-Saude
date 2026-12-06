package main.java.com.tungtungsaude.classes_dominio.subClasses;
import java.util.Date;

import main.java.com.tungtungsaude.classes_dominio.Enum.Prioridade;
import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;
import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.Enum.Especialidade;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalInelegivelException;

public class AtendimentoEmergencia extends Consulta{
    private Prioridade prioridade;

    public AtendimentoEmergencia(Date dataConsulta, Date horario,String motivo,ProfissionalSaude profissional,Paciente paciente,Especialidade especialidade,Prioridade prioridade){
        super(dataConsulta,horario, motivo, profissional, paciente, especialidade);
        this.prioridade=prioridade;
        
    }
        public void assignarProfissional(ProfissionalSaude profissional) throws ProfissionalIndisponivelException, ProfissionalInelegivelException{
        if(profissional.VerificarDisponibilidade()){
            if(profissional.getEspecialidades().contains(this.getEspecialidade())){

                this.setProfissional(profissional);
                profissional.setDisponibilidade(false);
            }
            else{
                throw new ProfissionalInelegivelException("Esse profissional não possui a especialidade necessaria");
            }
        }
        else{
        throw new ProfissionalIndisponivelException ("Profissional não disponível");            
        }
        
    }
        public Prioridade getPrioridade() {
            return prioridade;
        }
        public void setPrioridade(Prioridade prioridade) {
            this.prioridade = prioridade;
        }
    

}
