package main.java.com.tungtungsaude.classes_dominio;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.AtendimentoIndisponivelException;
public class Agenda {

    private Map<String, Agendamento> agendamentos;

    public Agenda() {
        this.agendamentos = new HashMap<>();
    }

    public boolean verificarDisponibilidade(LocalDateTime inicio, LocalDateTime fim, ProfissionalSaude profissional,Paciente paciente)
    throws AtendimentoIndisponivelException{

        if (inicio == null || fim == null || profissional == null || paciente == null) {
            throw new AtendimentoIndisponivelException("Dados do agendamento não podem ser nulos");
        }

        if (!inicio.isBefore(fim)) {
            throw new AtendimentoIndisponivelException("O início deve ser anterior ao fim");
        }

        for (Agendamento existente : agendamentos.values()) {

            if (existente.isCancelado()) {
                continue;
            }

            boolean conflitoHorario = inicio.isBefore(existente.getFim()) && fim.isAfter(existente.getInicio());

            boolean mesmoProfissional = existente.getProfissional().equals(profissional);

            boolean mesmoPaciente = existente.getPaciente().equals(paciente);

            if (conflitoHorario && (mesmoProfissional || mesmoPaciente)) {
                return false;
            }
        }

        return true;
    }

    public String agendar( LocalDateTime inicio, LocalDateTime fim, ProfissionalSaude profissional,Paciente paciente)
    throws AtendimentoIndisponivelException{

        if (!verificarDisponibilidade(inicio, fim, profissional, paciente)) {
            throw new AtendimentoIndisponivelException("Horário indisponível");
        }

        String id = UUID.randomUUID().toString();

        agendamentos.put(id, new Agendamento(inicio, fim, profissional, paciente));

        return id;
    }

    public Agendamento buscar(String id) {
        return agendamentos.get(id);
    }

    public void cancelar(String id) {
        Agendamento agendamento = agendamentos.get(id);

        if (agendamento != null) {
            agendamento.setCancelado(true);
        }
    }

    public Map<String, Agendamento> getAgendamentos() {
        return Map.copyOf(agendamentos);
    }

    public static class Agendamento {

        private LocalDateTime inicio;
        private LocalDateTime fim;
        private ProfissionalSaude profissional;
        private Paciente paciente;
        private boolean cancelado;

        public Agendamento(
                LocalDateTime inicio,
                LocalDateTime fim,
                ProfissionalSaude profissional,
                Paciente paciente) {

            this.inicio = inicio;
            this.fim = fim;
            this.profissional = profissional;
            this.paciente = paciente;
            this.cancelado = false;
        }

        public LocalDateTime getInicio() {
            return inicio;
        }

        public LocalDateTime getFim() {
            return fim;
        }

        public ProfissionalSaude getProfissional() {
            return profissional;
        }

        public Paciente getPaciente() {
            return paciente;
        }

        public boolean isCancelado() {
            return cancelado;
        }

        public void setCancelado(boolean cancelado) {
            this.cancelado = cancelado;
        }
    }
}
