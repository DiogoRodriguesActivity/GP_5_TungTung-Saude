package main.java.com.tungtungsaude.classes_dominio.subClasses;

import java.util.Date;

import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;
import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.Enum.Especialidade;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalInelegivelException;

public class ConsultaEspecializada extends Consulta{
    


    // public void buscarEspecialista()

    public ConsultaEspecializada(Date dataConsulta, Date horario,String motivo,ProfissionalSaude profissional,Paciente paciente,Especialidade especialidade){
        super(dataConsulta,horario,motivo,profissional,paciente,especialidade);
    }
    public ConsultaEspecializada(){
        super();
    }
@Override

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


}
