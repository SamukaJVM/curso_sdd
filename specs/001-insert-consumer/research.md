# Pesquisa e Decisões Técnicas

Não restaram itens `NEEDS CLARIFICATION`. Abaixo estão as decisões tomadas a partir da entrada do usuário e da spec.

## 1. Stack base

- **Decisão**: Java 21, Spring Boot 3.5.16, Maven.
- **Justificativa**: versões definidas pelo usuário. Maven é o padrão do ecossistema e simplifica a configuração do JaCoCo.
- **Alternativas**: Gradle (sem vantagem para um módulo único).
- **Ponto de atenção**: a versão 3.5.16 foi informada pelo usuário; confirmar na geração do `pom.xml` que ela resolve no Maven Central e, se não resolver, usar a patch 3.5.x mais recente.

## 2. Validação de requisições (Spring Validation)

- **Decisão**: `spring-boot-starter-validation` no DTO de entrada, só para presença (`@NotBlank`) de nome, CPF e CEP (RF-002). Regras de negócio (CPF com dígitos verificadores, nome 3–100 após trim, CEP com 8 dígitos) ficam em value objects do domínio.
- **Justificativa**: o `application` não pode importar frameworks (princípio IV) e a spec exige que o erro de CPF venha antes da consulta externa (RF-003). Validar o formato no domínio evita duplicar regra e mantém a ordem exigida.
- **Alternativas**: anotações customizadas (`@Cpf`) no adaptador — rejeitado por duplicar regra de negócio fora do core.

## 3. Documentação da API (Swagger)

- **Decisão**: `springdoc-openapi-starter-webmvc-ui` 2.8.x, com Swagger UI em `/swagger-ui.html` e especificação em `/v3/api-docs`. Anotações `@Operation`/`@ApiResponse` apenas no controller e DTOs (adaptador).
- **Justificativa**: springdoc é a opção compatível com Spring Boot 3; springfox não é mantido.
- **Alternativas**: springfox (obsoleto).

## 4. Integração com API de endereço (Feign)

- **Decisão**: `spring-cloud-starter-openfeign` com BOM Spring Cloud 2025.0.x (linha compatível com Boot 3.5). URL base em propriedade `address-api.url` (padrão `http://localhost:8082`). `connectTimeout` e `readTimeout` de 5 s, sem `Retryer` (`Retryer.NEVER_RETRY`) conforme RF-011.
- **Tradução de erros**: o `AddressFeignAdapter` converte `404` (`FeignException.NotFound`) em `AddressNotFoundException`; erros de conexão/timeout/5xx em `AddressServiceUnavailableException`. Resposta 200 com `city` ou `state` vazios também vira `AddressNotFoundException` (RF-012). `street` e `neighborhood` ausentes viram vazios.
- **Contrato externo**: `GET /addresses/{zip_code}` → `200 {"street","city","state"}`. O contrato não traz bairro, então bairro fica vazio.
- **Justificativa**: o Feign fica atrás da porta `FindAddressByZipCodePort`; o core não conhece Feign.
- **Alternativas**: RestClient/WebClient (usuário pediu Feign).
- **Assunção**: o 404 é a resposta da API para CEP inexistente (contrato informa só o 200).

## 5. Persistência e unicidade do CPF

- **Decisão**: Spring Data MongoDB, `localhost:27017`, database `hexagonal`, coleção `customers`. CPF salvo só com dígitos, com índice único (`@Indexed(unique = true)` ou criação explícita em `MongoConfig`). `DuplicateKeyException` é traduzida no adaptador em `CpfAlreadyInUseException`.
- **Justificativa**: a checagem prévia por `existsByCpf` dá resposta rápida, mas só o índice único garante CS-005 sob concorrência (RF-010). As duas camadas são usadas: pré-checagem para evitar consulta externa desnecessária e índice como garantia final.
- **Alternativas**: apenas pré-checagem (corrida possível); transações (exigem replica set e são desnecessárias para um único documento).
- **Atenção**: `auto-index-creation` precisa estar habilitado em `application.yml`, pois o Spring Data MongoDB 4+ o desliga por padrão.

## 6. Tratamento de erros

- **Decisão**: `@RestControllerAdvice` no adaptador de entrada, retornando `ProblemDetail` (RFC 7807, pt-BR nas mensagens ao usuário).

| Situação | HTTP |
|----------|------|
| Campo ausente/vazio, CPF inválido, nome fora de 3–100 | 400 |
| CEP inexistente/inválido ou endereço sem cidade/estado | 404 |
| CPF já cadastrado | 409 |
| Serviço de endereço indisponível/timeout | 503 |

- **CPF mascarado**: `Cpf.masked()` (ex.: `***.456.789-**`) é o único formato usado em mensagens de exceção e logs (RF-013). `Cpf.toString()` também devolve a forma mascarada, para evitar vazamento acidental.
- **Atenção**: um CEP malformado é tratado como "endereço não encontrado" (404), como pede a RF-005, sem chamar a API externa.

## 7. Estratégia de testes e cobertura

- **Unitários (JUnit 5 + Mockito)**: value objects, `RegisterCustomerService` (portas simuladas), mappers, `AddressFeignAdapter` e `CustomerMongoAdapter` com dependências simuladas.
- **Integração**: `@SpringBootTest` + MockMvc com **WireMock** simulando a API de endereços (200, 404, 5xx, atraso > 5 s) e MongoDB real via Testcontainers (alternativa: Flapdoodle embedded). Cobrem unicidade concorrente e o fluxo completo.
- **Cobertura**: JaCoCo com `check` em `verify`, mínimo 90% de linhas e de branches no escopo do projeto, excluindo apenas a classe `main` (`HexagonalApplication`) e DTOs triviais, se necessário.
- **Alternativa de Mongo para testes**: o Testcontainers exige Docker. Se o Docker não estiver disponível no ambiente, usar Flapdoodle; decisão final registrada em `tasks.md`.

## 8. Observabilidade

- **Decisão**: logs com SLF4J nos adaptadores e no caso de uso, sempre com CPF mascarado; nada de dados sensíveis adicionais.
