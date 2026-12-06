package main.java.com.tungtungsaude.classes_dominio;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;

@Entity
@Table(name = "pacientes")
public class Paciente {

    @Id
    private String idPaciente;
    @Column(nullable = false, unique = true)
    private String cpf;
    @Column(nullable = false)
    private String nome;
    private LocalDate dataNascimento;
    private String telefone;
    @ElementCollection
    @CollectionTable(name = "paciente_telefones", joinColumns = @JoinColumn(name = "paciente_id"))
    @Column(name = "telefone")
    private List<String> telefoneOutro;
    private String endereco;
    private String email;
    private String idAcompanhante;
    private String acompanhanteNome;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "historico_id")
    private Historico historico;

    public Paciente() {
        this.telefoneOutro = new ArrayList<>();
        this.historico = new Historico();
    }

    public Paciente(String idPaciente, String cpf, String nome, LocalDate dataNascimento, String telefone, String endereco, String email) {
        this();
        this.idPaciente = idPaciente;
        setCpf(cpf);
        setNome(nome);
        setDataNascimento(dataNascimento);
        this.telefone = telefone;
        this.endereco = endereco;
        setEmail(email);
    }

    public Paciente(String idPaciente, String cpf, String nome, LocalDate dataNascimento, String telefone, String endereco, String email, String idAcompanhante, String acompanhanteNome) {
        this(idPaciente, cpf, nome, dataNascimento, telefone, endereco, email);
        this.idAcompanhante = idAcompanhante;
        this.acompanhanteNome = acompanhanteNome;
    }

    private static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        return valor.trim();
    }

    private static String validarCpf(String cpf) {
        String limpo = exigirTexto(cpf, "CPF");
        String digitos = limpo.replaceAll("\\D", "");
        if (digitos.length() != 11) {
            throw new IllegalArgumentException("CPF inválido: deve ter 11 dígitos");
        }
        return limpo;
    }

    public int getIdade() {
        if (dataNascimento == null) {
            return -1;
        }
        return Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    public void adicionarTelefoneOutro(String telefone) {
        if (telefone != null && !telefone.isBlank()) {
            telefoneOutro.add(telefone.trim());
        }
    }

    public void adicionarConsulta(Consulta consulta) {
        if (historico == null) {
            historico = new Historico();
        }
        historico.adicionarConsulta(consulta);
    }

    public void adicionarInternacao(Internacao internacao) {
        if (historico == null) {
            historico = new Historico();
        }
        historico.adicionarInternacao(internacao);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Paciente outro = (Paciente) o;
        if (idPaciente != null && !idPaciente.isBlank()
                && outro.idPaciente != null && !outro.idPaciente.isBlank()) {
            return idPaciente.equals(outro.idPaciente);
        }
        return cpf != null && cpf.equals(outro.cpf);
    }

    @Override
    public int hashCode() {
        if (idPaciente != null && !idPaciente.isBlank()) {
            return Objects.hash(idPaciente);
        }
        return Objects.hash(cpf);
    }

    @Override
    public String toString() {
        return "Paciente{id='" + idPaciente + "', nome='" + nome + "', cpf='" + cpf + "'}";
    }

    public String getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(String idPaciente) {
        this.idPaciente = idPaciente;
    }

    public String getIdAcompanhante() {
        return idAcompanhante;
    }

    public void setIdAcompanhante(String idAcompanhante) {
        this.idAcompanhante = idAcompanhante;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = validarCpf(cpf);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = exigirTexto(nome, "Nome");
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        if (dataNascimento == null) {
            throw new IllegalArgumentException("Data de nascimento não pode ser nula");
        }
        if (dataNascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento não pode estar no futuro");
        }
        this.dataNascimento = dataNascimento;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public List<String> getTelefoneOutro() {
        return new ArrayList<>(telefoneOutro);
    }

    public void setTelefoneOutro(List<String> telefoneOutro) {
        this.telefoneOutro = telefoneOutro == null ? new ArrayList<>() : new ArrayList<>(telefoneOutro);
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido");
        }
        this.email = email == null ? null : email.trim();
    }

    public Historico getHistorico() {
        return historico;
    }

    public void setHistorico(Historico historico) {
        this.historico = historico;
    }

    public String getAcompanhanteNome() {
        return acompanhanteNome;
    }

    public void setAcompanhanteNome(String acompanhanteNome) {
        this.acompanhanteNome = acompanhanteNome;
    }
}
