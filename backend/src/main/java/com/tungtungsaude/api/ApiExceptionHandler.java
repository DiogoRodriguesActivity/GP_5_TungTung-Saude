package main.java.com.tungtungsaude.api;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.AtendimentoIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIncompativelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.QuartoSemVagasException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> tratarStatus(
            ResponseStatusException erro, HttpServletRequest requisicao) {
        HttpStatus status = HttpStatus.valueOf(erro.getStatusCode().value());
        return resposta(status, status.getReasonPhrase(), erro.getReason(), requisicao);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> tratarValidacao(
            IllegalArgumentException erro, HttpServletRequest requisicao) {
        return resposta(HttpStatus.BAD_REQUEST, "Requisição inválida", erro.getMessage(), requisicao);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> tratarCorpoInvalido(
            HttpMessageNotReadableException erro, HttpServletRequest requisicao) {
        return resposta(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "O corpo da requisição está ausente ou contém JSON inválido.", requisicao);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> tratarDuplicidade(
            DataIntegrityViolationException erro, HttpServletRequest requisicao) {
        return resposta(HttpStatus.CONFLICT, "Conflito", "Já existe um registro com esses dados.", requisicao);
    }

    @ExceptionHandler({
            IllegalStateException.class,
            AtendimentoIndisponivelException.class,
            ProfissionalIncompativelException.class,
            QuartoSemVagasException.class
    })
    public ResponseEntity<Map<String, Object>> tratarConflitoDeDominio(
            RuntimeException erro, HttpServletRequest requisicao) {
        return resposta(HttpStatus.CONFLICT, "Conflito", erro.getMessage(), requisicao);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> tratarErroInterno(
            Exception erro, HttpServletRequest requisicao) {
        LOGGER.error("Erro não tratado na API em {}", requisicao.getRequestURI(), erro);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Não foi possível processar a solicitação.", requisicao);
    }

    private ResponseEntity<Map<String, Object>> resposta(
            HttpStatus status, String erro, String mensagem, HttpServletRequest requisicao) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("timestamp", Instant.now().toString());
        corpo.put("status", status.value());
        corpo.put("error", erro);
        corpo.put("message", mensagem == null ? erro : mensagem);
        corpo.put("path", requisicao.getRequestURI());
        return ResponseEntity.status(status).body(corpo);
    }
}
