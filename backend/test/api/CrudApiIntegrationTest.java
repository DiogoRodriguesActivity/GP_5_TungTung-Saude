package main.java.com.tungtungsaude.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import main.java.com.tungtungsaude.classes_dominio.Quarto;
import main.java.com.tungtungsaude.repository.QuartoRepository;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:sqlite::memory:",
        "spring.datasource.hikari.maximum-pool-size=1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class CrudApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private QuartoRepository quartoRepository;

    @Test
    void persistePacientePeloRepositorioJpa() throws Exception {
        String id = "TST" + UUID.randomUUID().toString().substring(0, 8);
        String cpf = cpfUnico();
        Map<String, Object> paciente = Map.of(
                "id", id,
                "nome", "Paciente de integração",
                "cpf", cpf,
                "dataNascimento", "2000-01-01",
                "telefone", "31999999999");

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paciente)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nome").value("Paciente de integração"));

        mockMvc.perform(get("/api/pacientes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cpf").value(cpf));

        mockMvc.perform(get("/api/pacientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')]".formatted(id), hasSize(1)));

        mockMvc.perform(put("/api/pacientes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nome", "Paciente atualizado"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Paciente atualizado"));

        mockMvc.perform(delete("/api/pacientes/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/pacientes/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void retornaErrosPadronizadosParaValidacaoERecursosPendentes() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nome", "Paciente inválido",
                                "cpf", "12345678901",
                                "dataNascimento", "data-inválida"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Data inválida; utilize AAAA-MM-DD."));

        mockMvc.perform(get("/api/recurso-inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/recurso-inexistente"));

        mockMvc.perform(get("/api/consultas"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Recurso não integrado à API: consultas"));

        mockMvc.perform(get("/api/internacoes"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Recurso não integrado à API: internacoes"));

        mockMvc.perform(get("/api/quartos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void consultaQuartoPersistidoPeloRepositorioJpa() throws Exception {
        String numero = "QT" + UUID.randomUUID().toString().substring(0, 8);
        quartoRepository.save(new Quarto(numero, "2", 3));

        mockMvc.perform(get("/api/quartos/{id}", numero))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(numero))
                .andExpect(jsonPath("$.capacidadeMaxima").value(3))
                .andExpect(jsonPath("$.situacaoAtual").value("Disponível"));
    }

    private String cpfUnico() {
        return String.format("%011d", Math.abs(System.nanoTime() % 100_000_000_000L));
    }
}
