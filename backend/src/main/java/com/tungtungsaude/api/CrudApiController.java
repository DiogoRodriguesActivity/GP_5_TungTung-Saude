package main.java.com.tungtungsaude.api;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.repository.PacienteRepository;
import main.java.com.tungtungsaude.repository.QuartoRepository;

@RestController
@RequestMapping("/api")
public class CrudApiController {

    private final PacienteRepository pacientes;
    private final QuartoRepository quartos;
    private final ApiResourceMapper mapper;

    public CrudApiController(
            PacienteRepository pacientes,
            QuartoRepository quartos,
            ApiResourceMapper mapper) {
        this.pacientes = pacientes;
        this.quartos = quartos;
        this.mapper = mapper;
    }

    @GetMapping("/pacientes")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listarPacientes() {
        return pacientes.findAll().stream().map(mapper::paraApi).toList();
    }

    @GetMapping("/pacientes/{id}")
    @Transactional(readOnly = true)
    public Map<String, Object> buscarPaciente(@PathVariable String id) {
        return mapper.paraApi(buscar(pacientes::findById, "Paciente", id));
    }

    @PostMapping("/pacientes")
    @Transactional
    public ResponseEntity<Map<String, Object>> criarPaciente(@RequestBody Map<String, Object> dados) {
        Paciente paciente = mapper.novoPaciente(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.paraApi(pacientes.save(paciente)));
    }

    @PutMapping("/pacientes/{id}")
    @Transactional
    public Map<String, Object> atualizarPaciente(
            @PathVariable String id, @RequestBody Map<String, Object> dados) {
        Paciente paciente = buscar(pacientes::findById, "Paciente", id);
        mapper.atualizarPaciente(paciente, dados);
        return mapper.paraApi(pacientes.save(paciente));
    }

    @DeleteMapping("/pacientes/{id}")
    @Transactional
    public ResponseEntity<Void> excluirPaciente(@PathVariable String id) {
        pacientes.delete(buscar(pacientes::findById, "Paciente", id));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/quartos")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listarQuartos() {
        return quartos.findAll().stream().map(mapper::paraApi).toList();
    }

    @GetMapping("/quartos/{id}")
    @Transactional(readOnly = true)
    public Map<String, Object> buscarQuarto(@PathVariable String id) {
        return mapper.paraApi(buscar(quartos::findById, "Quarto", id));
    }

    @GetMapping("/{recurso}")
    public void recursoIndisponivel(@PathVariable String recurso) {
        throw naoEncontrado("Recurso não integrado à API: " + recurso);
    }

    @GetMapping("/{recurso}/{id}")
    public void registroIndisponivel(@PathVariable String recurso, @PathVariable String id) {
        throw naoEncontrado("Recurso não integrado à API: " + recurso);
    }

    @PostMapping("/{recurso}")
    public void criacaoIndisponivel(@PathVariable String recurso) {
        throw naoEncontrado("Criação não integrada para o recurso: " + recurso);
    }

    @PutMapping("/{recurso}/{id}")
    public void atualizacaoIndisponivel(@PathVariable String recurso, @PathVariable String id) {
        throw naoEncontrado("Atualização não integrada para o recurso: " + recurso);
    }

    @DeleteMapping("/{recurso}/{id}")
    public void exclusaoIndisponivel(@PathVariable String recurso, @PathVariable String id) {
        throw naoEncontrado("Exclusão não integrada para o recurso: " + recurso);
    }

    private <T> T buscar(
            Function<String, java.util.Optional<T>> repositorio, String tipo, String id) {
        return repositorio.apply(id)
                .orElseThrow(() -> naoEncontrado(tipo + " não encontrado: " + id));
    }

    private ResponseStatusException naoEncontrado(String mensagem) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, mensagem);
    }
}
