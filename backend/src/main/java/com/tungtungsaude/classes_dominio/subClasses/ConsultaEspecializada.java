package main.java.com.tungtungsaude.classes_dominio.subClasses;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;
import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.Enum.Especialidade;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.AtendimentoIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIncompativelException;
import java.time.LocalDateTime;
@Entity
@DiscriminatorValue("ESPECIALIZADA")
public class ConsultaEspecializada extends Consulta{
    



    public ConsultaEspecializada(LocalDateTime dataConsulta,String motivo,ProfissionalSaude profissional,Paciente paciente,Especialidade especialidade){
        super(dataConsulta,motivo,profissional,paciente,especialidade);
    }
@Override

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


}
