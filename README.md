# Sistema Hospitalar — Sprint 3

Projeto acadêmico da disciplina de **Programação Modular** (Engenharia de Software — PUC Minas), desenvolvido em **Java 17 + Spring Boot**, banco em memória **H2** e front-end integrado em `src/main/resources/static/`.

## Como executar pela IDE ou terminal
1. Abra a pasta raiz do projeto no **IntelliJ IDEA** ou **VS Code**.
2. Execute a classe principal `SistemaHospitalarApplication` (ou rode `mvn spring-boot:run`).
3. Ao iniciar, um `CommandLineRunner` carrega automaticamente dados de exemplo no H2 para demonstração.
4. Acesse no navegador:
   - Sistema Web completo (Dashboard, Indicadores, Cadastros, Filtros e Alertas): `http://localhost:8080`
   - Console do Banco H2: `http://localhost:8080/h2-console` (`JDBC URL`: `jdbc:h2:mem:sistema_hospitalar`, usuário: `sa`, senha vazia)

## Principais Recursos (Sprint 2 + Sprint 3)
- **Exceções personalizadas (`exception`):**
  - `AtendimentoIndisponivelException` (HTTP 409): conflito de horário do profissional, conflito simultâneo do paciente, profissional indisponível ou sala cirúrgica já reservada.
  - `ProfissionalIncompativelException` (HTTP 400): especialidade incompatível em consulta especializada ou profissional não habilitado para cirurgia/rotina.
  - `QuartoSemVagasException` (HTTP 409): tentativa de internar paciente em quarto lotado/indisponível.
- **Controle de internações:** bloqueia internação simultânea do mesmo paciente, respeita a capacidade máxima do quarto, atualiza disponibilidade automaticamente na alta e mantém histórico completo com datas de entrada e saída.
- **Interfaces Funcionais (`Predicate`, `Comparator`, `Function` + Lambdas/Streams):**
  - Filtragem genérica de atendimentos, consultas, emergências, quartos e internações (`filtrarAtendimentos`, `filtrarConsultas`, `filtrarQuartos`, `filtrarInternacoes`).
  - Ordenação de emergências por prioridade (`CRITICA` → `ALTA` → `MODERADA` → `BAIXA`) via `ordenarEmergencias(Comparator)`.
  - Indicadores gerenciais em `/indicadores` (`consultas-periodo`, `atendimentos-por-modalidade`, `quartos`, `atendimentos-por-profissional`, `resumo`).
- **Testes automatizados (JUnit 5):** cobertura de cenários de sucesso e de falha com verificação explícita de todas as exceções personalizadas.

Veja exemplos prontos de requisições em [`testes-api.http`](testes-api.http).
