# Sistema Hospitalar — Sprint 2

Projeto acadêmico da disciplina de **Programação Modular** (Engenharia de Software — PUC Minas), evoluindo o front-end e o modelo de domínio da Sprint 1 com um back-end Java + Spring Boot e banco de dados em memória **H2**.

## Tecnologias
- Java 17+
- Spring Boot 3 (Spring Web, Spring Data JPA, Bean Validation)
- Banco de dados em memória **H2** (sem necessidade de Docker ou serviços externos)
- Front-end HTML5 + CSS3 da Sprint 1 servido em `src/main/resources/static/`

## Como executar pela IDE ou terminal
1. Abra a pasta raiz do projeto no **IntelliJ IDEA** ou **VS Code**.
2. Execute a classe principal `SistemaHospitalarApplication` (ou rode `mvn spring-boot:run`).
3. Acesse no navegador:
   - Sistema Web (Sprint 1 integrada): `http://localhost:8080`
   - Console do Banco H2: `http://localhost:8080/h2-console` (`JDBC URL`: `jdbc:h2:mem:sistema_hospitalar`, usuário: `sa`, senha vazia)

## Estrutura de Pacotes (`br.com.sistemahospitalar`)
- `model`: classes de domínio com herança, polimorfismo, classes abstratas e encapsulamento
- `enums`: enums de domínio e controle de transição de estados
- `repository`: interfaces Spring Data JPA
- `service`: regras de negócio e validações de aplicação
- `controller`: endpoints REST em Português
- `exception`: tratamento centralizado de exceções HTTP

## Endpoints REST Principais
- `/pacientes` (CRUD + `GET/POST /pacientes/{id}/historico`)
- `/profissionais` (CRUD + `GET /profissionais/especialidade/{especialidade}` + encaminhamentos e procedimentos realizados)
- `/consultas` (agendamento, alteração de situação `PUT /consultas/{id}/situacao`, observações e listagem polimórfica `/consultas/atendimentos`)
- `/emergencias` (registro com prioridade e controle de status `AGUARDANDO_AVALIACAO`, `INICIADO`, `CONCLUIDO`)
- `/procedimentos-cirurgicos` (agendamento, iniciar, concluir e cancelar respeitando o fluxo obrigatório)
- `/quartos` (CRUD, filtro por disponibilidade/tipo e alteração de situação)
- `/internacoes` (registro com verificação de vaga/capacidade e `POST /internacoes/{id}/alta`)

Veja exemplos prontos de requisições em [`testes-api.http`](testes-api.http).
