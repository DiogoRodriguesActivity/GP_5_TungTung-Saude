package main.java.com.tungtungsaude.classes_dominio;

import java.util.ArrayList;
import java.time.LocalDate;

import main.java.com.tungtungsaude.classes_dominio.Exceptions.QuartoSemVagasException;

public class GerenciadorInternacoes {
    private ArrayList<Quarto> quartos;
    private ArrayList<Internacao> internacoes;

    public GerenciadorInternacoes() {
        this.quartos = new ArrayList<Quarto>();
        this.internacoes = new ArrayList<Internacao>();
    }

    public void adicionarQuarto(Quarto quarto) {
        quartos.add(quarto);
    }

    public Quarto buscarQuarto(String numero) {
        for (Quarto quarto : quartos) {
            if (quarto.getNumero().equals(numero)) {
                return quarto;
            }
        }
        return null;
    }

    public Internacao internarPaciente(Paciente paciente, String idConsulta, String numeroQuarto,
        LocalDate altaPrevista, String observacoes) throws QuartoSemVagasException {

        if (pacienteInternado(paciente.getIdPaciente())) {
            throw new IllegalStateException("Paciente " + paciente.getIdPaciente() + " já está internado");
        }

        Quarto quarto = buscarQuarto(numeroQuarto);
        if (quarto == null) {
            throw new IllegalArgumentException("Quarto " + numeroQuarto + " não encontrado");
        }

        quarto.assignarPacientes(1);

        Internacao internacao = new Internacao(paciente.getIdPaciente(), idConsulta, numeroQuarto,
            altaPrevista, observacoes);
        internacoes.add(internacao);

        if (paciente.getHistorico() != null) {
            paciente.getHistorico().adicionarInternacao(internacao);
        }
        return internacao;
    }

    public Internacao darAlta(Paciente paciente) {
        Internacao internacao = buscarInternacaoAtiva(paciente.getIdPaciente());
        if (internacao == null) {
            throw new IllegalStateException("Paciente " + paciente.getIdPaciente() + " não está internado");
        }

        internacao.registrarAlta();

        Quarto quarto = buscarQuarto(internacao.getIdQuarto());
        if (quarto != null) {
            quarto.liberarVaga();
        }
        return internacao;
    }

    public boolean pacienteInternado(String idPaciente) {
        return buscarInternacaoAtiva(idPaciente) != null;
    }

    public Internacao buscarInternacaoAtiva(String idPaciente) {
        for (Internacao internacao : internacoes) {
            if (internacao.getIdPaciente().equals(idPaciente) && internacao.estaAtiva()) {
                return internacao;
            }
        }
        return null;
    }

    public ArrayList<Internacao> buscarHistorico(String idPaciente) {
        ArrayList<Internacao> historico = new ArrayList<Internacao>();
        for (Internacao internacao : internacoes) {
            if (internacao.getIdPaciente().equals(idPaciente)) {
                historico.add(internacao);
            }
        }
        return historico;
    }

    public ArrayList<Internacao> getInternacoes() {
        return internacoes;
    }

    public ArrayList<Quarto> getQuartos() {
        return quartos;
    }
}
