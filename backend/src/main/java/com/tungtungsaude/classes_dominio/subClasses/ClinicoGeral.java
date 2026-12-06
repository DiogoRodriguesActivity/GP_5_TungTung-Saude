package main.java.com.tungtungsaude.classes_dominio.subClasses;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.Enum.Especialidade;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIncompativelException;
import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;

@Entity
@DiscriminatorValue("CLINICO_GERAL")
public class ClinicoGeral extends ProfissionalSaude {

    public ClinicoGeral(String registroProfissional, String nome, String telefone, String email) {
        super(registroProfissional, nome, telefone, email);
    }

    public Consulta encaminharPacienteConsultaEspecializada(Paciente paciente, Consulta consultaAtual, Especialidade especialidade) {
        if (consultaAtual == null || paciente == null || especialidade == null) {
            throw new IllegalArgumentException("Paciente, consulta atual e especialidade não podem ser nulos");
        }
        if (consultaAtual.getProfissional() == this && consultaAtual.getPaciente() == paciente) {
            this.setDisponibilidade(true);
            Consulta novaConsulta = new ConsultaEspecializada(
                    consultaAtual.getDataConsulta(),
                    "Encaminhamento para consulta especializada",
                    null,
                    paciente,
                    especialidade);
            return novaConsulta;
        } else {
            throw new ProfissionalIncompativelException("Esse profissional não está consultando esse paciente");
        }
    }

    public Consulta encaminharPacienteConsultaEspecializada(Paciente paciente, Consulta consultaAtual, Especialidade especialidade, LocalDateTime dataNovaConsulta, String motivo) {
        if (consultaAtual == null || paciente == null || especialidade == null) {
            throw new IllegalArgumentException("Paciente, consulta atual e especialidade não podem ser nulos");
        }
        if (consultaAtual.getProfissional() == this && consultaAtual.getPaciente() == paciente) {
            this.setDisponibilidade(true);
            return new ConsultaEspecializada(
                    dataNovaConsulta,
                    motivo,
                    null,
                    paciente,
                    especialidade);
        } else {
            throw new ProfissionalIncompativelException("Esse profissional não está consultando esse paciente");
        }
    }
}
