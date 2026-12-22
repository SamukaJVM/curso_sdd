# Especificação da Funcionalidade: Cadastro de Cliente com Endereço via CEP

**Branch da Funcionalidade**: `001-insert-consumer`

**Criado em**: 2026-12-22

**Status**: Rascunho

**Entrada**: Descrição do usuário: "Deve ser criado um endpoint de cadastro de cliente que receba nome, CPF e CEP na requisição; a partir do CEP informado, o sistema deve consultar uma API externa para obter os dados do endereço e, em seguida, salvar o cliente com as informações retornadas."

## Clarificações

### Sessão 2026-12-22

- Q: Quando o CEP existe, mas o serviço externo devolve o endereço incompleto, o cadastro deve ser concluído? → A: Sim. Apenas cidade e estado são obrigatórios; logradouro e bairro ficam vazios se não vierem.
- Q: Quanto tempo o sistema deve esperar o serviço externo de endereços antes de informar indisponibilidade? → A: 5 segundos, sem nova tentativa automática.
- Q: O CPF pode aparecer por inteiro em mensagens de erro e logs? → A: Não. Sempre mascarado (ex.: `***.456.789-**`).
- Q: Quais regras o nome do cliente deve cumprir? → A: Entre 3 e 100 caracteres, desconsiderando espaços nas pontas.

## Cenários de Usuário e Testes *(obrigatório)*

### História de Usuário 1 - Cadastrar cliente com dados válidos (Prioridade: P1)

O usuário informa nome, CPF e CEP. O sistema obtém o endereço correspondente ao CEP em um serviço externo de consulta de endereços e registra o cliente já com o endereço completo, sem que o usuário precise digitá-lo.

**Por que esta prioridade**: É o fluxo principal e o valor central da funcionalidade. Sem ele não há cadastro de clientes.

**Teste Independente**: Enviar um cadastro com nome, CPF e CEP válidos e verificar que o cliente foi registrado com os dados de endereço retornados pelo serviço externo.

**Cenários de Aceite**:

1. **Dado** que o usuário envia nome, CPF e CEP válidos, **Quando** o cadastro é solicitado, **Então** o sistema consulta o serviço externo com o CEP informado e salva o cliente com os dados de endereço retornados.
2. **Dado** que o cadastro foi concluído, **Quando** o usuário recebe a resposta, **Então** ela confirma o sucesso e apresenta os dados do cliente cadastrado, incluindo o endereço obtido.

---

### História de Usuário 2 - Rejeitar CEP inexistente ou inválido (Prioridade: P2)

Quando o CEP não corresponde a nenhum endereço, o usuário é informado de que o endereço não foi encontrado e nenhum cliente é registrado.

**Por que esta prioridade**: Evita clientes sem endereço confiável e dá ao usuário retorno claro para corrigir o CEP.

**Teste Independente**: Enviar um cadastro com CEP inexistente ou mal formado e verificar a mensagem de erro e a ausência de registro.

**Cenários de Aceite**:

1. **Dado** que o usuário envia um CEP inexistente ou inválido, **Quando** o cadastro é solicitado, **Então** o sistema retorna um erro informando que o endereço não foi encontrado e o cliente não é cadastrado.

---

### História de Usuário 3 - Impedir CPF duplicado (Prioridade: P2)

Um CPF só pode pertencer a um cliente. Ao tentar cadastrar um CPF já existente, o usuário é informado e nada é registrado.

**Por que esta prioridade**: Garante a unicidade do cliente e a integridade da base.

**Teste Independente**: Cadastrar um cliente e tentar cadastrar outro com o mesmo CPF; verificar a mensagem de erro e que só existe um registro.

**Cenários de Aceite**:

1. **Dado** que já existe um cliente com determinado CPF, **Quando** o usuário envia um novo cadastro com esse mesmo CPF, **Então** o sistema retorna um erro informando que o CPF já está em uso e o cadastro não é realizado.

---

### História de Usuário 4 - Rejeitar CPF com formato inválido (Prioridade: P2)

Um CPF com formato inválido é recusado com erro de validação, antes de qualquer outra etapa.

**Por que esta prioridade**: Impede dados inconsistentes e consultas desnecessárias ao serviço externo.

**Teste Independente**: Enviar cadastro com CPF malformado e verificar o erro de validação e a ausência de registro.

**Cenários de Aceite**:

1. **Dado** que o usuário envia um CPF com formato inválido, **Quando** o cadastro é solicitado, **Então** o sistema retorna um erro de validação informando que o CPF é inválido e o cadastro não é realizado.

---

### Casos de Borda

- O que acontece quando o nome, o CPF ou o CEP não são informados? O sistema recusa o cadastro com erro de validação indicando o campo ausente.
- O que acontece quando o serviço externo de endereços está indisponível ou demora a responder? O sistema informa que não foi possível obter o endereço no momento, não cadastra o cliente e permite nova tentativa manual. A espera máxima pelo serviço externo é de 5 segundos, sem nova tentativa automática.
- O que acontece quando o CEP é enviado com ou sem máscara (ex.: `01310-100` e `01310100`)? Ambos são aceitos e tratados como equivalentes.
- O que acontece quando o CPF é enviado com ou sem máscara? Ambos são aceitos e tratados como equivalentes, inclusive para a verificação de duplicidade.
- O que acontece com duas solicitações simultâneas com o mesmo CPF? Apenas um cadastro é concluído; a outra recebe o erro de CPF já em uso.
- O que acontece quando o CEP existe, mas o serviço externo não informa logradouro e/ou bairro (CEP geral de cidade)? O cadastro é concluído com esses campos vazios; cidade e estado são sempre exigidos.
- O que acontece quando o CPF é inválido e o CEP também? O erro de CPF é retornado primeiro, sem consultar o serviço externo.

## Requisitos *(obrigatório)*

### Requisitos Funcionais

- **RF-001**: O sistema DEVE oferecer um ponto de entrada para cadastro de cliente que receba nome, CPF e CEP.
- **RF-002**: O sistema DEVE recusar solicitações em que nome, CPF ou CEP estejam ausentes ou vazios, com erro de validação.
- **RF-003**: O sistema DEVE validar o formato do CPF (incluindo dígitos verificadores) antes de qualquer outra etapa e retornar erro de validação informando que o CPF é inválido quando não for válido.
- **RF-004**: O sistema DEVE consultar um serviço externo de endereços usando o CEP informado para obter os dados do endereço.
- **RF-005**: O sistema DEVE retornar erro informando que o endereço não foi encontrado quando o CEP for inexistente ou inválido, sem cadastrar o cliente.
- **RF-006**: O sistema DEVE retornar erro informando que o CPF já está em uso quando já existir cliente com esse CPF, sem cadastrar o cliente.
- **RF-007**: O sistema DEVE salvar o cliente com nome, CPF e os dados de endereço retornados pelo serviço externo somente quando todas as validações forem satisfeitas.
- **RF-008**: O sistema NÃO DEVE criar nenhum registro parcial quando qualquer validação ou consulta falhar.
- **RF-009**: O sistema DEVE tratar CPF e CEP de forma equivalente com ou sem máscara.
- **RF-010**: O sistema DEVE garantir a unicidade do CPF mesmo sob solicitações simultâneas.
- **RF-011**: O sistema DEVE informar, com mensagem distinta e clara, a indisponibilidade do serviço externo de endereços, sem cadastrar o cliente, quando ele não responder em até 5 segundos e sem repetir a consulta automaticamente.
- **RF-012**: O sistema DEVE concluir o cadastro quando o endereço retornado tiver ao menos cidade e estado, aceitando logradouro e bairro vazios. Se cidade ou estado vierem vazios, o endereço é tratado como não encontrado.
- **RF-013**: O sistema NÃO DEVE exibir o CPF completo em mensagens de erro nem em registros de log; ele DEVE aparecer sempre mascarado (ex.: `***.456.789-**`).
- **RF-014**: O sistema DEVE recusar, com erro de validação, nomes com menos de 3 ou mais de 100 caracteres, desconsiderando espaços no início e no fim.

### Entidades Principais

- **Cliente**: Pessoa cadastrada no sistema. Atributos: nome, CPF (identificador único de negócio) e endereço.
- **Endereço**: Dados de localização obtidos a partir do CEP (CEP, cidade e estado obrigatórios; logradouro e bairro opcionais), associados ao cliente no momento do cadastro.

## Critérios de Sucesso *(obrigatório)*

### Resultados Mensuráveis

- **CS-001**: Um usuário conclui o cadastro informando apenas três dados (nome, CPF e CEP), sem digitar o endereço.
- **CS-002**: 100% dos cadastros com CPF inválido, CPF duplicado ou CEP não encontrado são recusados sem criar nenhum registro.
- **CS-003**: Em 95% dos cadastros válidos, o usuário recebe a confirmação em até 3 segundos.
- **CS-004**: Em 100% dos casos de recusa, a mensagem permite identificar o motivo (CPF inválido, CPF em uso ou endereço não encontrado) sem apoio de suporte.
- **CS-005**: Nunca existem dois clientes com o mesmo CPF na base, inclusive com solicitações simultâneas.

## Premissas

- O cadastro é aberto a quem tem acesso ao ponto de entrada; autenticação e autorização estão fora do escopo desta funcionalidade.
- O CPF é validado por formato e dígitos verificadores; não há consulta a bases oficiais para confirmar a existência da pessoa.
- Existe um serviço externo de consulta de endereços por CEP, de acesso público e disponível ao sistema.
- O endereço é obtido uma única vez, no cadastro; atualização posterior do endereço está fora do escopo.
- Edição, consulta, listagem e exclusão de clientes estão fora do escopo.
- Complemento e número do endereço não fazem parte da entrada; apenas os dados retornados pelo CEP são salvos.
- Apenas clientes brasileiros (CPF e CEP do Brasil) são atendidos.
