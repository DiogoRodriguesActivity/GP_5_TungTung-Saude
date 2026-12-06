package main.java.com.tungtungsaude.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import main.java.com.tungtungsaude.classes_dominio.Enum.SituacaoConsulta;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.AtendimentoIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIncompativelException;
import main.java.com.tungtungsaude.classes_dominio.subClasses.AtendimentoEmergencia;
import main.java.com.tungtungsaude.classes_dominio.subClasses.Cirurgiao;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ClinicoGeral;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ConsultaEspecializada;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ConsultaRotina;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ProcedimentoCirurgico;
import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import main.java.com.tungtungsaude.repository.ConsultaRepository;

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

    private void validarSalaCirurgica(Consulta consulta) {}
}
