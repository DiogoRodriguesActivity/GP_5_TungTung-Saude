package main.java.com.tungtungsaude.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Repository
public class ApiRegistroRepository {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    private final JdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

    public ApiRegistroRepository(JdbcTemplate jdbc, ObjectMapper objectMapper) {
        this.jdbc = jdbc;
        this.objectMapper = objectMapper;
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS api_registros (
                    tipo TEXT NOT NULL,
                    id TEXT NOT NULL,
                    dados TEXT NOT NULL,
                    PRIMARY KEY (tipo, id)
                )
                """);
    }

    public List<Map<String, Object>> listar(String tipo) {
        return jdbc.query(
                "SELECT dados FROM api_registros WHERE tipo = ? ORDER BY rowid",
                (rs, rowNum) -> desserializar(rs.getString("dados")),
                tipo);
    }

    public Optional<Map<String, Object>> buscar(String tipo, String id) {
        return jdbc.query(
                "SELECT dados FROM api_registros WHERE tipo = ? AND id = ?",
                rs -> rs.next() ? Optional.of(desserializar(rs.getString("dados"))) : Optional.empty(),
                tipo, id);
    }

    public boolean existe(String tipo, String id) {
        Integer quantidade = jdbc.queryForObject(
                "SELECT COUNT(*) FROM api_registros WHERE tipo = ? AND id = ?",
                Integer.class, tipo, id);
        return quantidade != null && quantidade > 0;
    }

    public void salvar(String tipo, Map<String, Object> dados) {
        jdbc.update("""
                INSERT INTO api_registros (tipo, id, dados) VALUES (?, ?, ?)
                ON CONFLICT(tipo, id) DO UPDATE SET dados = excluded.dados
                """, tipo, String.valueOf(dados.get("id")), serializar(dados));
    }

    public boolean excluir(String tipo, String id) {
        return jdbc.update("DELETE FROM api_registros WHERE tipo = ? AND id = ?", tipo, id) > 0;
    }

    public boolean estaVazio() {
        Integer quantidade = jdbc.queryForObject(
                "SELECT COUNT(*) FROM api_registros", Integer.class);
        return quantidade == null || quantidade == 0;
    }

    private String serializar(Map<String, Object> dados) {
        try {
            return objectMapper.writeValueAsString(dados);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Não foi possível serializar o registro da API", e);
        }
    }

    private Map<String, Object> desserializar(String dados) {
        try {
            return objectMapper.readValue(dados, MAP_TYPE);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Não foi possível ler um registro salvo no banco de dados", e);
        }
    }
}
