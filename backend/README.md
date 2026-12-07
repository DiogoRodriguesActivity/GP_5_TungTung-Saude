# Tung Tung Saúde

## Executar

Requer Java 17 e Maven. Na pasta `backend`, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

O Spring Boot serve a interface e a API na mesma origem:

- Interface: http://localhost:8080/
- Verificação: http://localhost:8080/api/health
- API: `/api/health`, `/api/pacientes` e `/api/quartos`

Pacientes oferecem `GET`, `POST`, `PUT` e `DELETE`; quartos oferecem somente
leitura. As telas de consultas e profissionais ficam
bloqueadas porque as entidades JPA concretas não têm construtores sem
argumentos, e o repositório de profissionais ainda é um stub. Embora
`ConsultaService` e `ConsultaRepository` existam, o Hibernate não consegue
hidratar nem persistir essas entidades enquanto os mapeamentos não forem
corrigidos pelos responsáveis. As telas de internações e históricos também
permanecem bloqueadas até existirem os serviços e repositórios necessários.
Não há cópia de dados demonstrativos para tabelas paralelas.

Os dados integrados ficam persistidos no SQLite em
`backend/tungtung-saude.db`. Erros REST usam os campos `timestamp`, `status`,
`error`, `message` e `path`.
