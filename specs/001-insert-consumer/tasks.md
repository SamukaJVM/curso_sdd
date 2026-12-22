---

description: "Lista de tarefas para Cadastro de Cliente com Endereço via CEP"
---

# Tarefas: Cadastro de Cliente com Endereço via CEP

**Entrada**: Documentos de design em `/specs/001-insert-consumer/`

**Pré-requisitos**: [plan.md](./plan.md), [spec.md](./spec.md), [research.md](./research.md), [data-model.md](./data-model.md), [contracts/](./contracts/)

**Testes**: SOLICITADOS (JUnit, Mockito e WireMock; cobertura mínima de 90%). Cada história tem testes escritos antes da implementação.

**Organização**: Tarefas agrupadas por história de usuário. Pacote base: `com.cursosdd.hexagonal`, abreviado como `<base>` = `src/main/java/com/cursosdd/hexagonal` e `<test>` = `src/test/java/com/cursosdd/hexagonal`.

**Regras da constituição**: código, testes e comentários em inglês; `application` sem imports de Spring/Mongo/Feign; wiring somente em `config`.

## Formato: `[ID] [P?] [História] Descrição`

- **[P]**: pode rodar em paralelo (arquivos diferentes, sem dependências)
- **[USn]**: história de usuário correspondente

---

## Fase 1: Setup

- [ ] T001 Criar `pom.xml` com Java 21, Spring Boot 3.5.16 (confirmar que resolve; senão usar a 3.5.x mais recente), BOM Spring Cloud 2025.0.x e dependências: web, validation, data-mongodb, spring-cloud-starter-openfeign, springdoc-openapi-starter-webmvc-ui 2.8.x, e de teste: spring-boot-starter-test, WireMock, Testcontainers (mongodb, junit-jupiter) conforme [research.md](./research.md) itens 1 a 7
- [ ] T002 Configurar o plugin JaCoCo no `pom.xml` com `check` em `verify` exigindo 90% de linhas e branches, excluindo `HexagonalApplication`
- [ ] T003 [P] Criar a árvore de pacotes vazia conforme [plan.md](./plan.md) (`application/domain`, `application/usecases`, `application/ports/in`, `application/ports/out`, `adapters/in/rest`, `adapters/out/address`, `adapters/out/persistence`, `config`) e a classe `<base>/HexagonalApplication.java` com `@EnableFeignClients`
- [ ] T004 [P] Criar `src/main/resources/application.yml` com MongoDB (`localhost`, database `hexagonal`, `auto-index-creation: true`), `address-api.url: http://localhost:8082`, timeouts do Feign de 5000 ms e caminhos do springdoc
- [ ] T005 [P] Adicionar teste de arquitetura em `<test>/ArchitectureTest.java` (ArchUnit, adicionar ao `pom.xml`) garantindo que `application` não importa `adapters`, `config`, Spring, Mongo nem Feign

---

## Fase 2: Fundação (bloqueia todas as histórias)

**Propósito**: tipos de domínio, portas e exceções compartilhados.

- [ ] T006 [P] Criar as exceções de domínio em `<base>/application/domain/exception/` (`InvalidCpfException`, `InvalidCustomerNameException`, `AddressNotFoundException`, `AddressServiceUnavailableException`, `CpfAlreadyInUseException`), sem nunca incluir o CPF completo na mensagem (RF-013)
- [ ] T007 [P] Criar o value object `Cpf` em `<base>/application/domain/Cpf.java` conforme [data-model.md](./data-model.md) `Customer.cpf` (normalizar para dígitos, validar dígitos verificadores, `value()`, `masked()` e `toString()` mascarado) e teste unitário em `<test>/application/domain/CpfTest.java`
- [ ] T008 [P] Criar o value object `CustomerName` em `<base>/application/domain/CustomerName.java` conforme [data-model.md](./data-model.md) `Customer.name` e teste unitário em `<test>/application/domain/CustomerNameTest.java` (limites 2, 3, 100 e 101, e espaços nas pontas)
- [ ] T009 [P] Criar o value object `ZipCode` em `<base>/application/domain/ZipCode.java` conforme [data-model.md](./data-model.md) `Address.zipCode` (aceita com ou sem máscara; formato inválido lança `AddressNotFoundException`) e teste unitário em `<test>/application/domain/ZipCodeTest.java`
- [ ] T010 Criar `Address` em `<base>/application/domain/Address.java` conforme [data-model.md](./data-model.md) `Address.city`, `Address.state`, `Address.street` e `Address.neighborhood` (cidade e estado obrigatórios, senão `AddressNotFoundException`; logradouro e bairro nulos viram vazios) e teste unitário em `<test>/application/domain/AddressTest.java`
- [ ] T011 Criar `Customer` em `<base>/application/domain/Customer.java` conforme [data-model.md](./data-model.md) (`id`, `name`, `cpf`, `address`) e teste unitário em `<test>/application/domain/CustomerTest.java` (depende de T007, T008, T010)
- [ ] T012 [P] Criar as portas `<base>/application/ports/in/RegisterCustomerUseCase.java` (com comando de entrada contendo name, cpf e zipCode como `String`), `<base>/application/ports/out/FindAddressByZipCodePort.java` e `<base>/application/ports/out/CustomerRepositoryPort.java` (`existsByCpf`, `save`)
- [ ] T013 [P] Criar `<base>/config/OpenApiConfig.java` com metadados do Swagger (título e versão em pt-BR)

**Checkpoint**: domínio e portas prontos.

---

## Fase 3: História de Usuário 1 - Cadastrar cliente com dados válidos (P1) 🎯 MVP

**Objetivo**: `POST /customers` consulta o endereço pelo CEP e salva o cliente.

**Teste Independente**: com a API de endereços simulada (WireMock) e Mongo de teste, enviar nome, CPF e CEP válidos e receber `201` com endereço; o documento existe na coleção `customers`.

### Testes da História 1 (escrever primeiro, devem falhar)

- [ ] T014 [P] [US1] Teste unitário do caso de uso (Mockito nas portas) para o fluxo feliz em `<test>/application/usecases/RegisterCustomerServiceTest.java`
- [ ] T015 [P] [US1] Teste unitário de `AddressFeignAdapter` (Mockito no `AddressFeignClient`) em `<test>/adapters/out/address/AddressFeignAdapterTest.java`: mapeia a resposta 200 e preenche logradouro e bairro vazios quando ausentes (RF-012)
- [ ] T016 [P] [US1] Teste unitário de `CustomerDocumentMapper` e `CustomerMongoAdapter` (Mockito no repositório Spring Data) em `<test>/adapters/out/persistence/CustomerMongoAdapterTest.java`
- [ ] T017 [P] [US1] Teste unitário de `CustomerRestMapper` em `<test>/adapters/in/rest/CustomerRestMapperTest.java` (CPF da resposta mascarado)
- [ ] T018 [P] [US1] Teste de integração do fluxo completo em `<test>/adapters/in/rest/RegisterCustomerIntegrationTest.java` (`@SpringBootTest`, MockMvc, WireMock em `GET /addresses/{zip_code}` conforme [contracts/address-api.yaml](./contracts/address-api.yaml), MongoDB via Testcontainers): `201`, corpo conforme [contracts/customers-api.yaml](./contracts/customers-api.yaml), CEP com e sem máscara, e endereço sem `street` (RF-009, RF-012)

### Implementação da História 1

- [ ] T019 [US1] Implementar `RegisterCustomerService` em `<base>/application/usecases/RegisterCustomerService.java`: criar `CustomerName`, `Cpf` e `ZipCode`, consultar o endereço e salvar, na ordem de [data-model.md](./data-model.md)
- [ ] T020 [P] [US1] Criar `AddressApiResponse` em `<base>/adapters/out/address/dto/` e `AddressFeignClient` em `<base>/adapters/out/address/AddressFeignClient.java` (`GET /addresses/{zip_code}`, URL por propriedade `address-api.url`)
- [ ] T021 [US1] Implementar `AddressFeignAdapter` em `<base>/adapters/out/address/AddressFeignAdapter.java` implementando `FindAddressByZipCodePort` (depende de T020)
- [ ] T022 [P] [US1] Criar `CustomerDocument` (índice único em `cpf`, conforme [data-model.md](./data-model.md) seção Persistência), `CustomerMongoRepository`, `CustomerDocumentMapper` e `CustomerMongoAdapter` em `<base>/adapters/out/persistence/`
- [ ] T023 [P] [US1] Criar DTOs `RegisterCustomerRequest` (`@NotBlank` em name, cpf e zipCode, com anotações Swagger), `CustomerResponse` e `AddressResponse` em `<base>/adapters/in/rest/dto/`, e `CustomerRestMapper`
- [ ] T024 [US1] Implementar `CustomerController` em `<base>/adapters/in/rest/CustomerController.java` (`POST /customers`, `@Valid`, `201`, anotações `@Operation` e `@ApiResponse`; depende de T019 e T023)
- [ ] T025 [US1] Criar `<base>/config/UseCaseConfig.java` (bean de `RegisterCustomerService`) e `<base>/config/FeignConfig.java` (timeouts de 5 s e `Retryer.NEVER_RETRY`, RF-011)
- [ ] T026 [US1] Adicionar logs SLF4J com CPF mascarado ao caso de uso e aos adaptadores (RF-013)

**Checkpoint**: história 1 funcional e testável sozinha (MVP).

---

## Fase 4: História de Usuário 2 - Rejeitar CEP inexistente ou inválido (P2)

**Objetivo**: erro claro quando o endereço não é encontrado, ou o serviço de endereços falha, sem registrar cliente.

**Teste Independente**: CEP desconhecido (WireMock 404) retorna `404`; serviço fora do ar ou lento retorna `503`; a coleção continua vazia.

### Testes da História 2

- [ ] T027 [P] [US2] Estender `RegisterCustomerServiceTest` com CEP malformado (a porta de endereço não é chamada e nada é salvo) em `<test>/application/usecases/RegisterCustomerServiceTest.java`
- [ ] T028 [P] [US2] Estender `AddressFeignAdapterTest` com 404 → `AddressNotFoundException`, 5xx e falha de conexão → `AddressServiceUnavailableException`, cidade ou estado vazios → `AddressNotFoundException` em `<test>/adapters/out/address/AddressFeignAdapterTest.java`
- [ ] T029 [P] [US2] Teste de integração em `<test>/adapters/in/rest/AddressFailureIntegrationTest.java`: WireMock com 404 (→ `404`), 500 (→ `503`) e atraso acima de 5 s (→ `503` sem segunda chamada, RF-011), e nenhum documento criado (RF-008)

### Implementação da História 2

- [ ] T030 [US2] Tratar `FeignException.NotFound`, outros `FeignException` e `RetryableException` em `AddressFeignAdapter` em `<base>/adapters/out/address/AddressFeignAdapter.java`
- [ ] T031 [US2] Criar `GlobalExceptionHandler` em `<base>/adapters/in/rest/GlobalExceptionHandler.java` (`ProblemDetail`) mapeando `AddressNotFoundException` → 404 e `AddressServiceUnavailableException` → 503, com mensagens distintas em pt-BR (RF-005, RF-011)

**Checkpoint**: histórias 1 e 2 funcionam de forma independente.

---

## Fase 5: História de Usuário 3 - Impedir CPF duplicado (P2)

**Objetivo**: um CPF só pode pertencer a um cliente, inclusive sob concorrência.

**Teste Independente**: cadastrar duas vezes o mesmo CPF (com e sem máscara) e verificar `201` seguido de `409`, com um único registro.

### Testes da História 3

- [ ] T032 [P] [US3] Estender `RegisterCustomerServiceTest` com `existsByCpf` verdadeiro → `CpfAlreadyInUseException`, sem consultar endereço nem salvar, em `<test>/application/usecases/RegisterCustomerServiceTest.java`
- [ ] T033 [P] [US3] Estender `CustomerMongoAdapterTest` com `DuplicateKeyException` → `CpfAlreadyInUseException` em `<test>/adapters/out/persistence/CustomerMongoAdapterTest.java`
- [ ] T034 [P] [US3] Teste de integração em `<test>/adapters/in/rest/DuplicateCpfIntegrationTest.java`: segundo cadastro com CPF mascarado e depois sem máscara → `409`, e várias requisições simultâneas com o mesmo CPF resultam em exatamente um `201` (RF-010, CS-005)

### Implementação da História 3

- [ ] T035 [US3] Chamar `existsByCpf` antes da consulta de endereço em `RegisterCustomerService` (`<base>/application/usecases/RegisterCustomerService.java`)
- [ ] T036 [US3] Traduzir `DuplicateKeyException` em `CpfAlreadyInUseException` em `CustomerMongoAdapter` (`<base>/adapters/out/persistence/CustomerMongoAdapter.java`)
- [ ] T037 [US3] Mapear `CpfAlreadyInUseException` → 409 em `GlobalExceptionHandler` (`<base>/adapters/in/rest/GlobalExceptionHandler.java`), com CPF mascarado na mensagem

**Checkpoint**: unicidade garantida.

---

## Fase 6: História de Usuário 4 - Rejeitar CPF com formato inválido (P2)

**Objetivo**: CPF inválido, campos ausentes e nome fora do limite são recusados antes de qualquer consulta externa.

**Teste Independente**: enviar CPF malformado e verificar `400` e que o WireMock não recebeu chamadas.

### Testes da História 4

- [ ] T038 [P] [US4] Estender `RegisterCustomerServiceTest` com CPF inválido e CEP inválido juntos (erro de CPF primeiro, nenhuma porta chamada) e nome inválido, em `<test>/application/usecases/RegisterCustomerServiceTest.java`
- [ ] T039 [P] [US4] Teste de integração em `<test>/adapters/in/rest/RequestValidationIntegrationTest.java`: CPF inválido, campos ausentes ou vazios, nome com 2 e 101 caracteres → `400`; nenhuma chamada ao WireMock; resposta e logs sem CPF completo (RF-002, RF-003, RF-013, RF-014)

### Implementação da História 4

- [ ] T040 [US4] Garantir em `RegisterCustomerService` que `Cpf` e `CustomerName` são criados antes de qualquer porta de saída (`<base>/application/usecases/RegisterCustomerService.java`)
- [ ] T041 [US4] Mapear `InvalidCpfException`, `InvalidCustomerNameException` e `MethodArgumentNotValidException` → 400 em `GlobalExceptionHandler` (`<base>/adapters/in/rest/GlobalExceptionHandler.java`), com mensagem que indica o campo e CPF mascarado

**Checkpoint**: todas as histórias funcionam.

---

## Fase 7: Polimento

- [ ] T042 [P] Teste unitário de `GlobalExceptionHandler` cobrindo todos os mapeamentos em `<test>/adapters/in/rest/GlobalExceptionHandlerTest.java`
- [ ] T043 [P] Teste de contexto com `/v3/api-docs` e `/swagger-ui.html` acessíveis em `<test>/config/OpenApiIntegrationTest.java`
- [ ] T044 Rodar `mvn verify`, conferir o relatório JaCoCo (≥ 90%) e adicionar testes para as lacunas encontradas
- [ ] T045 Revisar Clean Code e conformidade com a constituição (nomes, funções pequenas, regra de dependência, ausência de comentários redundantes)
- [ ] T046 Validar os oito cenários de [quickstart.md](./quickstart.md) com a aplicação em execução
- [ ] T047 [P] Criar `README.md` em pt-BR com como executar, testar e acessar o Swagger

---

## Dependências e Ordem de Execução

- **Fase 1** → **Fase 2** → **Fases 3 a 6** → **Fase 7**.
- **US1** não depende de outras histórias (MVP).
- **US2, US3 e US4** dependem da US1 (estendem o mesmo caso de uso, adaptadores e `GlobalExceptionHandler`), mas são testáveis de forma independente. Como compartilham arquivos, executar em sequência: US2 → US3 → US4 (ou na ordem de prioridade que preferir).
- Dentro de cada história: testes primeiro (devem falhar), depois implementação.

### Oportunidades de paralelismo

- Setup: T003, T004 e T005.
- Fundação: T006 a T009, T012 e T013 em paralelo; T010 e T011 em seguida.
- US1: testes T014 a T018 juntos; T020, T022 e T023 juntos.
- Em cada história, as tarefas de teste marcadas [P] rodam juntas.
- Polimento: T042, T043 e T047.

### Exemplo: História 1

```text
Em paralelo: T014, T015, T016, T017, T018
Em paralelo: T020, T022, T023
Depois: T019, T021, T024, T025, T026
```

## Estratégia de Implementação

1. **MVP**: Fases 1, 2 e 3; validar o cadastro feliz de ponta a ponta.
2. **Incremental**: adicionar US2 (falhas do endereço), US3 (CPF duplicado) e US4 (validações), validando cada uma.
3. **Fechamento**: Fase 7 com cobertura ≥ 90% e validação do quickstart.

## Observações

- Se o Docker não estiver disponível, trocar Testcontainers por Flapdoodle em T001 e T018 (ver [research.md](./research.md) item 7).
- Fazer commit após cada tarefa ou grupo lógico, com mensagens descritivas em pt-BR.
