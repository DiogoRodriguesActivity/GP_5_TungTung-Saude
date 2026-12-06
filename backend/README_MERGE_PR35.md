# Backend juntado — sua estrutura nova + a estrutura dela (PR #35)

Base: `main` atual do GitHub `DiogoRodriguesActivity/GP_5_TungTung-Saude`
(que já inclui suas exceções novas `AtendimentoIndisponivelException` /
`ProfissionalIncompativelException`, o JPA/SQLite e a limpeza do
`ProfissionalIndisponivelException` em `ProfissionalSaude.java`).

Juntado com: branch `feat-backend/internacoes-quartos` da lore-camisx,
PR #35 — Pessoa 2, Internações e quartos.

## O que foi juntado, arquivo por arquivo

Sua estrutura (mantida, sem apagar nada):
- `backend/pom.xml` com JPA + `sqlite-jdbc` + `hibernate-community-dialects`
- `backend/src/main/resources/application.properties` com SQLite
- `backend/src/main/java/com/tungtungsaude/api/`, `repository/`, `service/`
- `classes_dominio/Agenda.java`, `Paciente.java`, `Historico.java`,
  `superClasses/`, `subClasses/`, `Enum/`
- `Exceptions/AtendimentoIndisponivelException.java` e
  `ProfissionalIncompativelException.java` (suas, Passo 1)

Estrutura dela (mantida do jeito que ela fez):
- `classes_dominio/GerenciadorInternacoes.java` — novo, lógica intacta.
  Só `package` e import da exceção ajustados para
  `main.java.com.tungtungsaude.classes_dominio`.
- `classes_dominio/Exceptions/QuartoSemVagasException.java` — nova, intacta.
- `test/classes_dominio/GerenciadorInternacoesTest.java` — novo, os 12
  testes dela intactos. Só `package` e import ajustados.

Arquivos fundidos (JPA da main + métodos dela):
- `classes_dominio/Quarto.java`
  - `@Entity` da main mantido.
  - `assignarPacientes` com `<=`, agora joga `QuartoSemVagasException`.
  - `liberarPacientes(int)` da main mantido.
  - `liberarVaga()` e `getVagasDisponiveis()` dela adicionados.
- `classes_dominio/Internacao.java`
  - `@Entity` e `@ManyToOne paciente/profissional/quarto` da main mantidos.
  - Construtores antigos da main mantidos.
  - Construtor dela adicionado: `(idPaciente, idConsulta, idQuarto,
    altaPrevista, observacoes)`, com `horario`/`dataEntrada` = agora.
  - Campo `idPaciente` adicionado.
  - `darAlta(Date)` da main mantido.
  - `registrarAlta()` e `estaAtiva()` dela adicionados.
  - `registrarAlta()` só marca a data. Quem libera a vaga é
    `GerenciadorInternacoes.darAlta()`, via `quarto.liberarVaga()`.

`pom.xml`:
- Só foi adicionada a linha dela:
  `<testSourceDirectory>test</testSourceDirectory>`
  depois de `<sourceDirectory>src</sourceDirectory>`.
  Nada do JPA foi removido.

Apagado (e só ele):
- `classes_dominio/Exceptions/QuartoCheioException.java`
  Substituído por `QuartoSemVagasException`. Nenhum outro arquivo usava ele.

Não foi copiado nada de `backend/src/classes_dominio/` da branch dela.
Aquele é o caminho antigo. Não há classe duplicada neste backend.

## Como usar

1. Substitua a pasta `backend/` do seu projeto por esta `backend/`.
   (Faça backup da sua antes, ou commite o que tiver pendente.)
2. Na branch `feat-backend/internacoes-quartos` (ou numa branch nova a
   partir da `main`), copie estes arquivos para dentro e commite.
3. Rode:
   ```bash
   cd backend
   ./mvnw test
   ./mvnw spring-boot:run
   ```
   Os 12 testes do `GerenciadorInternacoesTest` devem passar.
4. Só depois mergeie a PR #35 no GitHub.

## Limitação

Não foi possível compilar aqui: esta máquina não tem Java instalado.
Verificação de compilação e testes precisa ser feita na sua máquina
com `./mvnw test`. Antes de enviar, foram verificados:
- zero referência a `QuartoCheioException`, `ProfissionalInelegivelException`
  e `ProfissionalIndisponivelException`;
- zero `package classes_dominio;` antigo;
- zero classe duplicada;
- zero arquivo `.class` / `target/` no zip.
