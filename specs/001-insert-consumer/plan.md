# Plano de Implementação: Cadastro de Cliente com Endereço via CEP

**Branch**: `001-insert-consumer` | **Data**: 2026-12-22 | **Spec**: [spec.md](./spec.md)

## Resumo

Expor `POST /customers` que recebe nome, CPF e CEP, consulta o endereço na API externa (`GET /addresses/{zip_code}`) e persiste o cliente no MongoDB. A solução segue Arquitetura Hexagonal: o `application` (domínio, caso de uso e portas) é Java puro; a API REST (Spring Web + Validation + Swagger), o cliente Feign e a persistência Mongo ficam em `adapters`; toda a montagem fica em `config`. A unicidade do CPF é garantida por índice único no MongoDB (RF-010), e o timeout de 5 s do serviço externo é configurado no Feign (RF-011). Detalhes das decisões em [research.md](./research.md).

## Contexto Técnico

**Linguagem/Versão**: Java 21

**Dependências Principais**: Spring Boot 3.5.16 (web, validation, data-mongodb), Spring Cloud OpenFeign (BOM Spring Cloud 2025.0.x, compatível com Boot 3.5), springdoc-openapi-starter-webmvc-ui 2.8.x (Swagger UI)

**Armazenamento**: MongoDB (host `localhost`, database `hexagonal`), coleção `customers`, índice único em `cpf`

**Testes**: JUnit 5, Mockito, WireMock (spring-cloud-contract-wiremock ou wiremock-standalone), Spring Boot Test; Testcontainers/MongoDB para integração (ver research.md); JaCoCo com regra de cobertura mínima de 90%

**Plataforma Alvo**: Servidor Linux (JVM 21)

**Tipo de Projeto**: web-service (módulo Maven único)

**Metas de Desempenho**: 95% dos cadastros válidos respondidos em até 3 s (CS-003)

**Restrições**: timeout de 5 s no serviço de endereços, sem retentativa (RF-011); CPF sempre mascarado em erros e logs (RF-013); cobertura ≥ 90%

**Escala/Escopo**: um endpoint, uma entidade (Cliente), uma integração externa (`http://localhost:8082`)

## Verificação da Constituição

*PORTÃO: deve passar antes da Fase 0. Reavaliar após a Fase 1.*

| Princípio | Avaliação | Como o plano atende |
|-----------|-----------|---------------------|
| I. Clean Code | ✅ | Classes pequenas, nomes em inglês que revelam intenção, exceções de domínio explícitas |
| II. SOLID | ✅ | Portas pequenas (`RegisterCustomerUseCase`, `FindAddressByZipCodePort`, `CustomerRepositoryPort`); caso de uso depende só de abstrações |
| III. Hexagonal | ✅ | Toda comunicação externa passa por porta de entrada/saída |
| IV. Regra de dependência | ✅ | `application` sem Spring/Mongo/Feign; validações do domínio em Java puro; wiring em `config` (use case instanciado via `@Bean`, sem `@Service` no core) |
| V. Idioma | ✅ | Docs em pt-BR; código, testes e comentários em inglês |
| Estrutura de pacotes | ✅ | Apenas `application`, `adapters`, `config` |
| Testes | ✅ | Unitários no core (sem infraestrutura); integração nos adaptadores (WireMock, Mongo) |

**Resultado do portão**: aprovado, sem violações. Complexity Tracking não é necessário.

**Reavaliação pós-Fase 1**: aprovado. O desenho em [data-model.md](./data-model.md) e [contracts/](./contracts/) mantém DTOs e anotações de Bean Validation/Swagger nos adaptadores; o domínio valida CPF, CEP, nome e endereço por conta própria.

## Estrutura do Projeto

### Documentação (esta funcionalidade)

```text
specs/001-insert-consumer/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── customers-api.yaml        # API exposta (OpenAPI)
│   └── address-api.yaml          # API externa consumida
└── tasks.md                      # Gerado por /speckit-tasks
```

### Código-Fonte (raiz do repositório)

```text
pom.xml
src/
├── main/
│   ├── java/com/cursosdd/hexagonal/
│   │   ├── HexagonalApplication.java
│   │   ├── application/
│   │   │   ├── domain/
│   │   │   │   ├── Customer.java
│   │   │   │   ├── Address.java
│   │   │   │   ├── Cpf.java                        # value object (valida, mascara)
│   │   │   │   ├── ZipCode.java                    # value object
│   │   │   │   ├── CustomerName.java               # value object (3–100)
│   │   │   │   └── exception/
│   │   │   │       ├── InvalidCpfException.java
│   │   │   │       ├── InvalidCustomerNameException.java
│   │   │   │       ├── AddressNotFoundException.java
│   │   │   │       ├── AddressServiceUnavailableException.java
│   │   │   │       └── CpfAlreadyInUseException.java
│   │   │   ├── usecases/
│   │   │   │   └── RegisterCustomerService.java
│   │   │   └── ports/
│   │   │       ├── in/RegisterCustomerUseCase.java
│   │   │       └── out/
│   │   │           ├── FindAddressByZipCodePort.java
│   │   │           └── CustomerRepositoryPort.java
│   │   ├── adapters/
│   │   │   ├── in/rest/
│   │   │   │   ├── CustomerController.java
│   │   │   │   ├── dto/{RegisterCustomerRequest,CustomerResponse,AddressResponse}.java
│   │   │   │   ├── CustomerRestMapper.java
│   │   │   │   └── GlobalExceptionHandler.java     # ProblemDetail (RFC 7807)
│   │   │   └── out/
│   │   │       ├── address/
│   │   │       │   ├── AddressFeignClient.java
│   │   │       │   ├── AddressFeignAdapter.java
│   │   │       │   └── dto/AddressApiResponse.java
│   │   │       └── persistence/
│   │   │           ├── CustomerDocument.java
│   │   │           ├── CustomerMongoRepository.java
│   │   │           ├── CustomerMongoAdapter.java
│   │   │           └── CustomerDocumentMapper.java
│   │   └── config/
│   │       ├── UseCaseConfig.java                  # wiring dos beans do core
│   │       ├── FeignConfig.java                    # timeouts 5 s, sem retry
│   │       ├── MongoConfig.java                    # índice único em cpf
│   │       └── OpenApiConfig.java
│   └── resources/application.yml
└── test/
    ├── java/com/cursosdd/hexagonal/
    │   ├── application/                            # unitários (JUnit + Mockito)
    │   └── adapters/                               # integração (WireMock, MockMvc, Mongo)
    └── resources/
```

**Decisão de Estrutura**: projeto Maven de módulo único, com os três pacotes de topo exigidos pela constituição sob `com.cursosdd.hexagonal`. Nenhum pacote de topo adicional.

## Complexity Tracking

Sem violações; seção não aplicável.
