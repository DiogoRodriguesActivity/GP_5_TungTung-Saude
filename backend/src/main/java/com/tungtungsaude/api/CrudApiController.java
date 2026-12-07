package main.java.com.tungtungsaude.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import main.java.com.tungtungsaude.repository.ApiRegistroRepository;

@RestController
@RequestMapping({"/api", ""})
public class CrudApiController {

    private static final Set<String> TIPOS = Set.of(
            "pacientes", "profissionais", "consultas", "internacoes", "quartos", "historicos");
    private static final Set<String> STATUS_CONSULTA = Set.of(
            "AGENDADA", "CONFIRMADA", "EM_ATENDIMENTO", "CONCLUIDA", "CANCELADA", "NAO_COMPARECEU");

    private final ApiRegistroRepository registros;

    public CrudApiController(ApiRegistroRepository registros) {
        this.registros = registros;
    }

    @GetMapping("/{tipo}")
    public List<Map<String, Object>> listar(
            @PathVariable String tipo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String situacao,
            @RequestParam(required = false) String especialidade,
            @RequestParam(required = false) String profissionalId,
            @RequestParam(required = false) String pacienteId) {
        validarTipo(tipo);
        return registros.listar(tipo).stream()
                .filter(item -> correspondeStatus(tipo, status, item))
                .filter(item -> correspondeStatus(tipo, situacao, item))
                .filter(item -> igualOuSemFiltro(especialidade, item.get("especialidade")))
                .filter(item -> igualOuSemFiltro(profissionalId, item.get("profissionalId")))
                .filter(item -> igualOuSemFiltro(pacienteId, item.get("pacienteId")))
                .toList();
    }

    @GetMapping("/{tipo}/{id}")
    public Map<String, Object> buscar(@PathVariable String tipo, @PathVariable String id) {
        validarTipo(tipo);
        return registros.buscar(tipo, id)
                .orElseThrow(() -> naoEncontrado(tipo + " não encontrado: " + id));
    }

    @PostMapping("/{tipo}")
    @Transactional
    public ResponseEntity<Map<String, Object>> criar(
            @PathVariable String tipo, @RequestBody Map<String, Object> dados) {
        validarTipo(tipo);
        Map<String, Object> novo = new LinkedHashMap<>(dados);
        if (valor(novo, "id").isBlank()) {
            novo.put("id", gerarId(tipo));
        }
        aplicarPadroes(tipo, novo);
        validarRegistro(tipo, novo);
        if (registros.existe(tipo, valor(novo, "id"))) {
            throw conflito("Já existe um registro com esse id.");
        }
        registros.salvar(tipo, novo);
        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    @PutMapping("/{tipo}/{id}")
    @Transactional
    public Map<String, Object> atualizar(
            @PathVariable String tipo, @PathVariable String id,
            @RequestBody Map<String, Object> dados) {
        validarTipo(tipo);
        Map<String, Object> anterior = registros.buscar(tipo, id)
                .orElseThrow(() -> naoEncontrado(tipo + " não encontrado: " + id));
        Map<String, Object> atualizado = new LinkedHashMap<>(anterior);
        atualizado.putAll(dados);
        atualizado.put("id", id);
        aplicarPadroes(tipo, atualizado);
        validarRegistro(tipo, atualizado);
        registros.salvar(tipo, atualizado);
        return atualizado;
    }

    @DeleteMapping("/{tipo}/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable String tipo, @PathVariable String id) {
        validarTipo(tipo);
        registros.buscar(tipo, id)
                .orElseThrow(() -> naoEncontrado(tipo + " não encontrado: " + id));
        validarExclusao(tipo, id);
        registros.excluir(tipo, id);
        return ResponseEntity.noContent().build();
    }

    private void validarTipo(String tipo) {
        if (!TIPOS.contains(tipo)) {
            throw naoEncontrado("Recurso não encontrado: " + tipo);
        }
    }

    private void validarRegistro(String tipo, Map<String, Object> dados) {
        if (valor(dados, "id").isBlank()) {
            throw requisicaoInvalida("O campo id não pode ser vazio.");
        }
        switch (tipo) {
            case "pacientes" -> {
                exigirTexto(dados, "nome");
                String cpf = exigirTexto(dados, "cpf");
                if (!cpf.replaceAll("\\D", "").matches("\\d{11}")) {
                    throw requisicaoInvalida("O CPF deve conter 11 dígitos.");
                }
            }
            case "profissionais" -> {
                exigirTexto(dados, "nome");
                if (valor(dados, "crm", "registroProfissional", "registro").isBlank()) {
                    throw requisicaoInvalida("O registro profissional é obrigatório.");
                }
            }
            case "quartos" -> validarCapacidadeInformada(dados);
            case "consultas" -> validarConsultaRecebida(dados);
            case "internacoes" -> validarReferenciasRecebidas(dados);
            default -> {
                if (dados.size() < 2) {
                    throw requisicaoInvalida("O registro deve conter dados além do id.");
                }
            }
        }
    }

    private void validarCapacidadeInformada(Map<String, Object> dados) {
        exigirTexto(dados, "numeroIdentificacao");
        int maxima = inteiro(dados.get("capacidadeMaxima"), "capacidadeMaxima");
        int atual = inteiro(dados.getOrDefault("capacidadeAtual", 0), "capacidadeAtual");
        if (maxima < 1 || atual < 0 || atual > maxima) {
            throw requisicaoInvalida("A capacidade atual deve ficar entre zero e a capacidade máxima.");
        }
        dados.put("capacidadeMaxima", maxima);
        dados.put("capacidadeAtual", atual);
        dados.put("situacaoAtual", atual >= maxima ? "Ocupado" : "Disponível");
    }

    private void validarConsultaRecebida(Map<String, Object> dados) {
        exigirRelacionado("pacientes", exigirTexto(dados, "pacienteId"));
        exigirRelacionado("profissionais", exigirTexto(dados, "profissionalId"));
        String status = normalizarStatus(valor(dados, "status"));
        if (!STATUS_CONSULTA.contains(status)) {
            throw requisicaoInvalida("Situação de consulta inválida.");
        }
        dados.put("status", status);

        if (!valor(dados, "data").isBlank()) {
            dados.put("data", normalizarData(valor(dados, "data")));
        }
        if (!valor(dados, "horario").isBlank()) {
            dados.put("horario", normalizarHorario(valor(dados, "horario")));
        }
    }

    private void validarReferenciasRecebidas(Map<String, Object> dados) {
        exigirRelacionado("pacientes", exigirTexto(dados, "pacienteId"));
        exigirRelacionado("profissionais", exigirTexto(dados, "profissionalId"));
        String quartoId = valor(dados, "quartoId", "quarto");
        exigirRelacionado("quartos", quartoId);
        dados.put("quartoId", quartoId);
    }

    private void validarExclusao(String tipo, String id) {
        if (!Set.of("pacientes", "profissionais", "quartos").contains(tipo)) {
            return;
        }
        boolean relacionado = registros.listar("consultas").stream().anyMatch(consulta ->
                ("pacientes".equals(tipo) && id.equals(valor(consulta, "pacienteId")))
                        || ("profissionais".equals(tipo) && id.equals(valor(consulta, "profissionalId"))))
                || registros.listar("internacoes").stream().anyMatch(internacao ->
                        ("pacientes".equals(tipo) && id.equals(valor(internacao, "pacienteId")))
                                || ("profissionais".equals(tipo)
                                        && id.equals(valor(internacao, "profissionalId")))
                                || ("quartos".equals(tipo)
                                        && id.equals(valor(internacao, "quartoId", "quarto"))));
        if (relacionado) {
            throw conflito("Não é possível excluir um registro que possui dados vinculados.");
        }
    }

    private void aplicarPadroes(String tipo, Map<String, Object> dados) {
        if ("consultas".equals(tipo)) {
            dados.putIfAbsent("status", "AGENDADA");
        }
        if ("profissionais".equals(tipo)) {
            dados.putIfAbsent("disponibilidade", true);
        }
        if ("quartos".equals(tipo)) {
            dados.putIfAbsent("capacidadeAtual", 0);
        }
    }

    private Map<String, Object> exigirRelacionado(String tipo, String id) {
        if (id.isBlank()) {
            throw requisicaoInvalida("O identificador relacionado é obrigatório.");
        }
        return registros.buscar(tipo, id)
                .orElseThrow(() -> requisicaoInvalida(
                        "Registro relacionado não encontrado em " + tipo + ": " + id));
    }

    private int inteiro(Object valor, String campo) {
        try {
            return Integer.parseInt(String.valueOf(valor));
        } catch (NumberFormatException erro) {
            throw requisicaoInvalida("O campo " + campo + " deve ser numérico.");
        }
    }

    private String exigirTexto(Map<String, Object> dados, String campo) {
        String texto = valor(dados, campo);
        if (texto.isBlank()) {
            throw requisicaoInvalida("O campo " + campo + " é obrigatório.");
        }
        return texto;
    }

    private String normalizarData(String valor) {
        try {
            LocalDate data = valor.contains("/")
                    ? LocalDate.parse(valor, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : LocalDate.parse(valor);
            return data.toString();
        } catch (DateTimeParseException erro) {
            throw requisicaoInvalida("Data inválida; utilize o formato AAAA-MM-DD.");
        }
    }

    private String normalizarHorario(String valor) {
        try {
            return LocalTime.parse(valor).toString();
        } catch (DateTimeParseException erro) {
            throw requisicaoInvalida("Horário inválido; utilize o formato HH:MM.");
        }
    }

    private String normalizarStatus(String status) {
        String normalizado = status == null ? "" : status.trim().toUpperCase();
        return switch (normalizado) {
            case "REALIZADA" -> "CONCLUIDA";
            case "EM ATENDIMENTO" -> "EM_ATENDIMENTO";
            case "NAO COMPARECEU" -> "NAO_COMPARECEU";
            case "" -> "AGENDADA";
            default -> normalizado.replace(' ', '_');
        };
    }

    private boolean correspondeStatus(String tipo, String filtro, Map<String, Object> dados) {
        if (filtro == null || filtro.isBlank()) {
            return true;
        }
        String status = "quartos".equals(tipo)
                ? valor(dados, "situacaoAtual")
                : valor(dados, "status");
        return normalizarStatus(filtro).equals(normalizarStatus(status));
    }

    private boolean igualOuSemFiltro(String filtro, Object valor) {
        return filtro == null || filtro.isBlank()
                || filtro.equalsIgnoreCase(String.valueOf(valor));
    }

    private String valor(Map<String, Object> mapa, String... campos) {
        for (String campo : campos) {
            Object valor = mapa.get(campo);
            if (valor != null) {
                return String.valueOf(valor);
            }
        }
        return "";
    }

    private String gerarId(String tipo) {
        String prefixo = switch (tipo) {
            case "pacientes" -> "PAC";
            case "profissionais" -> "PRO";
            case "consultas" -> "CON";
            case "internacoes" -> "INT";
            case "quartos" -> "QUA";
            default -> "REG";
        };
        return prefixo + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private ResponseStatusException naoEncontrado(String mensagem) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, mensagem);
    }

    private ResponseStatusException requisicaoInvalida(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    private ResponseStatusException conflito(String mensagem) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
    }
}
