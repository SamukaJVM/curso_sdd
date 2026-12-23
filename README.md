# Cadastro de Cliente com Endereço via CEP

API REST que cadastra um cliente (nome, CPF e CEP), consulta o endereço na API externa de CEP e salva o cliente no MongoDB. O projeto segue Arquitetura Hexagonal (veja `.specify/memory/constitution.md`).

## Pré-requisitos

- Java 21 e Maven
- MongoDB em `localhost:27017` (database `hexagonal`)
- API de endereços em `http://localhost:8082` (`GET /addresses/{zip_code}`), configurável em `address-api.url`

## Como executar

```bash
mvn spring-boot:run
```

Exemplo:

```bash
curl -i -X POST http://localhost:8080/customers \
  -H 'Content-Type: application/json' \
  -d '{"name":"Maria da Silva","cpf":"123.456.789-09","zipCode":"38400-000"}'
```

Respostas: `201` (cadastrado), `400` (dados inválidos), `404` (CEP sem endereço), `409` (CPF já cadastrado) e `503` (serviço de endereços indisponível, timeout de 5 s). O CPF aparece sempre mascarado.

## Swagger

- Interface: <http://localhost:8080/swagger-ui.html>
- Especificação: <http://localhost:8080/v3/api-docs>

## Testes

```bash
mvn verify
```

Executa os testes unitários (JUnit e Mockito) e de integração (WireMock para a API de endereços e MongoDB real via Testcontainers, que exige Docker em execução). O JaCoCo falha o build se a cobertura de linhas ou de branches ficar abaixo de 90%. Relatório em `target/site/jacoco/index.html`.

## Estrutura

- `application`: domínio, casos de uso e portas (Java puro, sem frameworks)
- `adapters`: API REST, cliente Feign de endereços e persistência MongoDB
- `config`: montagem dos beans e configurações

Documentos de design em `specs/001-insert-consumer/`.
