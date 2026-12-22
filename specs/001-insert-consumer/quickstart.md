# Guia de Validação (Quickstart)

Valida a funcionalidade de ponta a ponta. Contratos em [contracts/](./contracts/); modelo em [data-model.md](./data-model.md).

## Pré-requisitos

- Java 21 e Maven
- MongoDB em `localhost:27017` (database `hexagonal`)
- API de endereços em `http://localhost:8082` (ou um stub; ver cenário 6)
- Docker, se os testes de integração usarem Testcontainers (ver [research.md](./research.md), item 7)

## Execução

```bash
mvn spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Cenários

| # | Entrada (`POST /customers`) | Resultado esperado |
|---|-----------------------------|--------------------|
| 1 | Nome, CPF válido e CEP existente | `201`, endereço da API externa, CPF mascarado |
| 2 | CEP inexistente (API externa devolve 404) | `404`, nenhum registro criado |
| 3 | CPF já cadastrado (com ou sem máscara) | `409`, um único registro |
| 4 | CPF inválido (e CEP inválido) | `400` de CPF, sem chamada à API externa |
| 5 | Nome com 2 ou 101 caracteres, ou campo ausente | `400` |
| 6 | API externa fora do ar ou com resposta acima de 5 s | `503`, nenhum registro criado |
| 7 | Endereço sem `street`, com cidade e estado | `201`, logradouro e bairro vazios |
| 8 | Duas requisições simultâneas com o mesmo CPF | Uma `201` e uma `409` |

Exemplo do cenário 1:

```bash
curl -i -X POST http://localhost:8080/customers \
  -H 'Content-Type: application/json' \
  -d '{"name":"Maria da Silva","cpf":"123.456.789-09","zipCode":"38400-000"}'
```

Em nenhum cenário de erro o CPF completo aparece na resposta nem nos logs.

## Testes automatizados e cobertura

```bash
mvn verify
```

- Executa testes unitários (JUnit/Mockito) e de integração (WireMock + MongoDB).
- O JaCoCo falha o build se a cobertura ficar abaixo de 90%.
- Relatório em `target/site/jacoco/index.html`.
