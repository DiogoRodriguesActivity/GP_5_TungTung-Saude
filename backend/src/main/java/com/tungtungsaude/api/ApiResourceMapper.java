package main.java.com.tungtungsaude.api;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.Quarto;

@Component
public class ApiResourceMapper {

    public Paciente novoPaciente(Map<String, Object> dados) {
        Paciente paciente = new Paciente();
        paciente.setIdPaciente(valor(dados, "id").isBlank()
                ? "PAC" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                : valor(dados, "id"));
        paciente.setCpf(valor(dados, "cpf"));
        paciente.setNome(valor(dados, "nome"));
        paciente.setDataNascimento(data(valor(dados, "dataNascimento")));
        atualizarCamposOpcionais(paciente, dados);
        return paciente;
    }

    public void atualizarPaciente(Paciente paciente, Map<String, Object> dados) {
        if (dados.containsKey("cpf")) {
            paciente.setCpf(valor(dados, "cpf"));
        }
        if (dados.containsKey("nome")) {
            paciente.setNome(valor(dados, "nome"));
        }
        if (dados.containsKey("dataNascimento")) {
            paciente.setDataNascimento(data(valor(dados, "dataNascimento")));
        }
        atualizarCamposOpcionais(paciente, dados);
    }

    public Map<String, Object> paraApi(Paciente paciente) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("id", paciente.getIdPaciente());
        dados.put("nome", paciente.getNome());
        dados.put("cpf", paciente.getCpf());
        dados.put("dataNascimento", paciente.getDataNascimento());
        dados.put("telefone", paciente.getTelefone());
        dados.put("telefoneOutro", paciente.getTelefoneOutro());
        dados.put("email", paciente.getEmail());
        dados.put("endereco", paciente.getEndereco());
        dados.put("acompanhante", paciente.getAcompanhanteNome());
        return dados;
    }

    public Map<String, Object> paraApi(Quarto quarto) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("id", quarto.getNumero());
        dados.put("numeroIdentificacao", quarto.getNumero());
        dados.put("andar", quarto.getAndar());
        dados.put("capacidadeMaxima", quarto.getCapacidadeMaxima());
        dados.put("capacidadeAtual", quarto.getCapacidadeAtual());
        dados.put("situacaoAtual", quarto.isSituacao() ? "Disponível" : "Ocupado");
        return dados;
    }

    private void atualizarCamposOpcionais(Paciente paciente, Map<String, Object> dados) {
        if (dados.containsKey("telefone")) {
            paciente.setTelefone(valor(dados, "telefone"));
        }
        if (dados.containsKey("email")) {
            paciente.setEmail(valor(dados, "email"));
        }
        if (dados.containsKey("endereco")) {
            paciente.setEndereco(valor(dados, "endereco"));
        }
        if (dados.containsKey("acompanhante")) {
            paciente.setAcompanhanteNome(valor(dados, "acompanhante"));
        }
    }

    private LocalDate data(String valor) {
        try {
            return valor.contains("/")
                    ? LocalDate.parse(valor, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : LocalDate.parse(valor);
        } catch (DateTimeParseException erro) {
            throw new IllegalArgumentException("Data inválida; utilize AAAA-MM-DD.");
        }
    }

    private String valor(Map<String, Object> dados, String campo) {
        Object valor = dados.get(campo);
        return valor == null ? "" : valor.toString().trim();
    }
}
