package main.java.com.tungtungsaude.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import main.java.com.tungtungsaude.classes_dominio.Enum.SituacaoConsulta;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.AtendimentoIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIncompativelException;
import main.java.com.tungtungsaude.classes_dominio.SalaCirurgica;
import main.java.com.tungtungsaude.classes_dominio.subClasses.AtendimentoEmergencia;
import main.java.com.tungtungsaude.classes_dominio.subClasses.Cirurgiao;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ClinicoGeral;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ConsultaEspecializada;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ConsultaRotina;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ProcedimentoCirurgico;
import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import main.java.com.tungtungsaude.repository.ConsultaRepository;

// Atenção, tomei pela minha cabeça mesmo que uma consulta vai ter ali uns 60 minutos, não tem como saber se uma consulta vai durar 
// 3 minutos ou 1 hora, então vou deixar uns 60 minutos que acredito que seja um tempo razoável pra uma consulta.


@Service
public class ConsultaService {

    public static final int DURACAO_MINUTOS = 60;

    private static final List<SituacaoConsulta> STATUS_ATIVOS = List.of(
            SituacaoConsulta.AGENDADA,
            SituacaoConsulta.CONFIRMADA,
            SituacaoConsulta.EM_ATENDIMENTO);

    private final ConsultaRepository repository;

    public ConsultaService(ConsultaRepository repository) {
        this.repository = repository;
    }

    public Consulta agendar(Consulta consulta) {
        if (consulta == null) {
            throw new IllegalArgumentException("Consulta não pode ser nula");
        }
        if (consulta.getDataConsulta() == null) {
            throw new AtendimentoIndisponivelException("Data da consulta não pode ser nula");
        }
        if (consulta.getProfissional() == null) {
            throw new IllegalArgumentException("Profissional responsável não pode ser nulo");
        }
        if (consulta.getPaciente() == null) {
            throw new IllegalArgumentException("Paciente não pode ser nulo");
        }

        validarCompatibilidade(consulta);

        LocalDateTime inicio = consulta.getDataConsulta();
        LocalDateTime fim = inicio.plusMinutes(DURACAO_MINUTOS);
        LocalDateTime inicioLimite = inicio.minusMinutes(DURACAO_MINUTOS);

        if (repository.existsConflitoProfissional(
                consulta.getProfissional(), STATUS_ATIVOS, inicioLimite, fim)) {
            throw new AtendimentoIndisponivelException(
                    "Profissional já tem atendimento nesse horário");
        }
        if (repository.existsConflitoPaciente(
                consulta.getPaciente(), STATUS_ATIVOS, inicioLimite, fim)) {
            throw new AtendimentoIndisponivelException(
                    "Paciente já tem atendimento nesse horário");
        }

        validarSalaCirurgica(consulta);

        return repository.save(consulta);
    }

    private void validarCompatibilidade(Consulta consulta) {
        if (consulta instanceof ProcedimentoCirurgico) {
            if (!(consulta.getProfissional() instanceof Cirurgiao)) {
                throw new ProfissionalIncompativelException(
                        "Procedimento cirúrgico só pode ser feito por um cirurgião");
            }
            return;
        }
        if (consulta instanceof ConsultaRotina) {
            if (!(consulta.getProfissional() instanceof ClinicoGeral)) {
                throw new ProfissionalIncompativelException(
                        "Consulta de rotina só pode ser feita por um clínico geral");
            }
            return;
        }
        if (consulta instanceof ConsultaEspecializada
                || consulta instanceof AtendimentoEmergencia) {
            if (consulta.getEspecialidade() != null
                    && !consulta.getProfissional().getEspecialidades()
                            .contains(consulta.getEspecialidade())) {
                throw new ProfissionalIncompativelException(
                        "Esse profissional não possui a especialidade necessária");
            }
        }
    }

    private void validarSalaCirurgica(Consulta consulta) {
        if (!(consulta instanceof ProcedimentoCirurgico)) {
            return;
        }
        ProcedimentoCirurgico procedimento = (ProcedimentoCirurgico) consulta;
        SalaCirurgica sala = procedimento.getSalaCirurgica();
        if (sala == null) {
            return;
        }
        LocalDateTime inicio = procedimento.getHorarioPrevisto() != null
                ? procedimento.getHorarioPrevisto()
                : procedimento.getDataConsulta();
        if (inicio == null) {
            throw new AtendimentoIndisponivelException(
                    "Horário previsto do procedimento não pode ser nulo");
        }
        LocalDateTime fim = procedimento.getHorarioFim() != null
                ? procedimento.getHorarioFim()
                : inicio.plusMinutes(DURACAO_MINUTOS);
        if (repository.existsConflitoSalaCirurgica(sala, STATUS_ATIVOS, inicio, fim)) {
            throw new AtendimentoIndisponivelException(
                    "Sala cirúrgica já reservada nesse período");
        }
    }
}
