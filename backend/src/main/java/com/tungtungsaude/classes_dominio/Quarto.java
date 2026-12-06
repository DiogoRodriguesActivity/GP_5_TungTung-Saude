package main.java.com.tungtungsaude.classes_dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import main.java.com.tungtungsaude.classes_dominio.Exceptions.QuartoSemVagasException;

@Entity
@Table(name = "quartos")
public class Quarto {
    @Id
    private String numero;
    private String andar;
    private int capacidadeMaxima;
    private int capacidadeAtual;
    private boolean situacao;

    protected Quarto() {
    }

    public Quarto(String numero, String andar, int capacidadeMaxima) {
        if (capacidadeMaxima < 1) {
            throw new IllegalArgumentException("Capacidade máxima deve ser ao menos 1");
        }
        this.numero = numero;
        this.andar = andar;
        this.capacidadeMaxima = capacidadeMaxima;
        this.capacidadeAtual = 0;
        this.situacao = true;
        VerificarDisponibilidade();
    }

    public void assignarPacientes(int quantidadePacientes) throws QuartoSemVagasException {
        if (quantidadePacientes < 1) {
            throw new IllegalArgumentException("Quantidade deve ser ao menos 1");
        }
        if (capacidadeAtual + quantidadePacientes <= capacidadeMaxima) {
            this.capacidadeAtual = capacidadeAtual + quantidadePacientes;
            VerificarDisponibilidade();
            System.out.println("Pacientes Assignados com sucesso");
        } else {
            throw new QuartoSemVagasException("Quarto " + numero + " não possui vagas suficientes");
        }
    }

    public void liberarPacientes(int quantidadePacientes) {
        if (quantidadePacientes < 1) {
            throw new IllegalArgumentException("Quantidade deve ser ao menos 1");
        }
        if (quantidadePacientes > capacidadeAtual) {
            throw new IllegalArgumentException("Não há tantos pacientes ocupando o quarto");
        }
        this.capacidadeAtual = capacidadeAtual - quantidadePacientes;
        VerificarDisponibilidade();
    }

    public void liberarVaga() {
        if (capacidadeAtual > 0) {
            this.capacidadeAtual = capacidadeAtual - 1;
        }
        VerificarDisponibilidade();
    }

    public int getVagasDisponiveis() {
        return capacidadeMaxima - capacidadeAtual;
    }

    public boolean VerificarDisponibilidade() {
        if (capacidadeAtual >= capacidadeMaxima) {
            situacao = false;
        } else {
            situacao = true;
        }
        return isSituacao();
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getAndar() {
        return andar;
    }

    public void setAndar(String andar) {
        this.andar = andar;
    }

    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(int capacidadeMaxima) {
        if (capacidadeMaxima < 1 || capacidadeMaxima < capacidadeAtual) {
            throw new IllegalArgumentException("Capacidade máxima inválida");
        }
        this.capacidadeMaxima = capacidadeMaxima;
        VerificarDisponibilidade();
    }

    public boolean isSituacao() {
        return situacao;
    }

    public void setSituacao(boolean situacao) {
        this.situacao = situacao;
    }

    public int getCapacidadeAtual() {
        return capacidadeAtual;
    }

    public void setCapacidadeAtual(int capacidadeAtual) {
        if (capacidadeAtual < 0 || capacidadeAtual > capacidadeMaxima) {
            throw new IllegalArgumentException("Capacidade atual inválida");
        }
        this.capacidadeAtual = capacidadeAtual;
        VerificarDisponibilidade();
    }
}
