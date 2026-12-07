# Tung Tung Saúde

## Executar

Requer Java 17 e Maven. Na pasta `backend`, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

O Spring Boot serve a interface e a API na mesma origem:

- Interface: http://localhost:8080/
- Verificação: http://localhost:8080/api/health
- API: `/api/pacientes`, `/api/profissionais`, `/api/consultas`,
  `/api/internacoes`, `/api/quartos` e `/api/historicos`

Os recursos CRUD aceitam `GET /api/{recurso}`, `GET /api/{recurso}/{id}`,
`POST /api/{recurso}`, `PUT /api/{recurso}/{id}` e
`DELETE /api/{recurso}/{id}`. Os dados ficam persistidos no SQLite em
`backend/tungtung-saude.db`; os dados demonstrativos são inseridos somente
quando o banco ainda está vazio. Erros REST usam os campos `timestamp`,
`status`, `error`, `message` e `path`.
