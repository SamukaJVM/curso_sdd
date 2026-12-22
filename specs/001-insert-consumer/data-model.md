# Modelo de Dados

Os nomes abaixo são os identificadores usados no código (inglês); a descrição é em pt-BR.

## Domínio (`application.domain`)

### Customer (Cliente)

| Campo | Tipo | Regras |
|-------|------|--------|
| `id` | `String` | Gerado na persistência; nulo antes de salvar |
| `name` | `CustomerName` | 3 a 100 caracteres, após remover espaços nas pontas (RF-014) |
| `cpf` | `Cpf` | Identificador único de negócio; dígitos verificadores válidos (RF-003) |
| `address` | `Address` | Obrigatório |

### Address (Endereço)

| Campo | Tipo | Regras |
|-------|------|--------|
| `zipCode` | `ZipCode` | 8 dígitos, com ou sem máscara (RF-009) |
| `street` | `String` | Opcional; vazio se não vier (RF-012) |
| `neighborhood` | `String` | Opcional; sempre vazio com o contrato atual da API externa |
| `city` | `String` | Obrigatório, não vazio |
| `state` | `String` | Obrigatório, não vazio |

### Value objects

- **Cpf**: normaliza para 11 dígitos, rejeita sequências repetidas e valida os dois dígitos verificadores. `value()` devolve só dígitos; `masked()` devolve `***.456.789-**`; `toString()` devolve a forma mascarada.
- **ZipCode**: normaliza para 8 dígitos; rejeita outro tamanho ou caracteres não numéricos. Falha como `AddressNotFoundException` (RF-005).
- **CustomerName**: aplica `trim` e valida o tamanho.

### Exceções de domínio

`InvalidCpfException`, `InvalidCustomerNameException`, `AddressNotFoundException`, `AddressServiceUnavailableException`, `CpfAlreadyInUseException`. Todas são `RuntimeException` e nenhuma carrega o CPF completo.

## Fluxo do caso de uso `RegisterCustomerService`

1. Criar `CustomerName` e `Cpf` (erros 400 antes de qualquer I/O; CPF é validado primeiro, RF-003 e borda de CPF + CEP inválidos).
2. Criar `ZipCode` (CEP malformado → endereço não encontrado, sem chamada externa).
3. Verificar `CustomerRepositoryPort.existsByCpf` → `CpfAlreadyInUseException`.
4. Consultar `FindAddressByZipCodePort` → `Address` (valida cidade e estado).
5. Salvar via `CustomerRepositoryPort.save`; se o índice único falhar, o adaptador lança `CpfAlreadyInUseException`.

Nada é persistido se qualquer etapa anterior falhar (RF-008).

## Persistência (`adapters.out.persistence`)

Coleção `customers` no database `hexagonal`:

| Campo do documento | Tipo | Observação |
|--------------------|------|------------|
| `_id` | `ObjectId` | Gerado pelo MongoDB |
| `name` | string | Nome já sem espaços nas pontas |
| `cpf` | string | Somente dígitos; **índice único** |
| `address.zipCode` | string | 8 dígitos |
| `address.street` | string | Pode ser vazio |
| `address.neighborhood` | string | Pode ser vazio |
| `address.city` | string | Obrigatório |
| `address.state` | string | Obrigatório |

`CustomerDocument` é distinto de `Customer`; o `CustomerDocumentMapper` faz a conversão, mantendo o domínio sem anotações do Spring Data.

## Transições de estado

Não há ciclo de vida: o cliente é criado uma única vez; edição e exclusão estão fora do escopo.
