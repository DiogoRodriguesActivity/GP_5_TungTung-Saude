package main.java.com.tungtungsaude.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

import main.java.com.tungtungsaude.classes_dominio.Exceptions.AtendimentoIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIncompativelException;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void converteExcecoesDosServicosEmConflitoHttp() {
        MockHttpServletRequest requisicao = new MockHttpServletRequest("POST", "/api/consultas");

        var indisponibilidade = handler.tratarConflitoDeDominio(
                new AtendimentoIndisponivelException("Horário ocupado"), requisicao);
        var incompatibilidade = handler.tratarConflitoDeDominio(
                new ProfissionalIncompativelException("Especialidade incompatível"), requisicao);

        assertEquals(HttpStatus.CONFLICT, indisponibilidade.getStatusCode());
        assertEquals("Horário ocupado", indisponibilidade.getBody().get("message"));
        assertEquals(HttpStatus.CONFLICT, incompatibilidade.getStatusCode());
        assertEquals("Especialidade incompatível", incompatibilidade.getBody().get("message"));
    }
}
