package main.java.com.tungtungsaude.api;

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

    @Test
    void persistePacienteEExecutaCrudPelaApi() throws Exception {
        String id = "TST" + UUID.randomUUID().toString().substring(0, 8);
        String cpf = String.format("%011d", Math.abs(System.nanoTime() % 100_000_000_000L));
        Map<String, Object> paciente = Map.of(
                "id", id, "nome", "Paciente de integração", "cpf", cpf,
                "dataNascimento", "2000-01-01", "telefone", "31999999999");

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paciente)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(get("/api/pacientes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Paciente de integração"));

        mockMvc.perform(put("/api/pacientes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nome", "Paciente atualizado", "cpf", cpf))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Paciente atualizado"));

        mockMvc.perform(delete("/api/pacientes/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void padronizaErrosEFiltraConsultasPersistidas() throws Exception {
        mockMvc.perform(get("/api/recurso-inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/recurso-inexistente"));

        Map<String, Object> consulta = Map.of(
                "pacienteId", "IWK3MFG",
                "profissionalId", "OI2034R",
                "data", "2030-01-02",
                "horario", "13:45",
                "motivo", "Consulta de integração",
                "status", "AGENDADA");
        mockMvc.perform(post("/api/consultas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(consulta)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/consultas")
                        .param("profissionalId", "OI2034R")
                        .param("status", "Agendada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.motivo == 'Consulta de integração')].length()").value(1));
    }

    @Test
    void persisteInternacaoComReferenciasDaApi() throws Exception {
        String internacaoId = "INT" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/internacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "id", internacaoId, "pacienteId", "P1L4KGN",
                                "profissionalId", "OI3023K", "quartoId", "JAKAOQR",
                                "dataEntrada", "2030-03-01", "dataPrevistaAlta", "2030-03-05"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(internacaoId));

        mockMvc.perform(get("/api/internacoes/{id}", internacaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pacienteId").value("P1L4KGN"))
                .andExpect(jsonPath("$.quartoId").value("JAKAOQR"));
    }
}
