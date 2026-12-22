<!--
Sync Impact Report (temporário, remover antes do commit)
- Mudança de versão: (template não preenchido) → 1.0.0
- Princípios adicionados: I. Clean Code; II. SOLID; III. Arquitetura Hexagonal;
  IV. Regra de Dependência e Isolamento do Core; V. Idioma: Documentação em pt-BR, Código em Inglês
- Seções adicionadas: Estrutura de Pacotes; Fluxo de Desenvolvimento e Qualidade; Governança
- Seções removidas: nenhuma
- TODOs adiados: nenhum. Nome do projeto inferido do diretório ("Curso SDD"); ajustar se necessário.
-->
# Curso SDD Constitution

## Core Principles

### I. Clean Code (INEGOCIÁVEL)
Todo código produzido MUST seguir os princípios de Clean Code:
- Nomes MUST ser significativos, pronunciáveis e revelar a intenção; abreviações obscuras são proibidas.
- Funções e métodos MUST ser pequenos, fazer uma única coisa e operar em um único nível de abstração.
- Duplicação MUST ser eliminada (DRY); código morto e comentários que apenas repetem o código MUST ser removidos.
- Comentários MUST explicar o "porquê", nunca o "o quê"; o código deve ser autoexplicativo.
- Tratamento de erros MUST usar exceções ou tipos de resultado explícitos, nunca códigos mágicos ou falhas silenciosas.

Justificativa: código legível reduz o custo de manutenção e o tempo de integração da equipe.

### II. SOLID (INEGOCIÁVEL)
Todo código produzido MUST respeitar os cinco princípios SOLID:
- **S** — Cada classe/módulo MUST ter uma única razão para mudar.
- **O** — Comportamento novo MUST ser adicionado por extensão, não por modificação de código estável.
- **L** — Subtipos MUST ser substituíveis por seus tipos base sem alterar a corretude.
- **I** — Interfaces (portas) MUST ser pequenas e coesas; clientes não dependem de métodos que não usam.
- **D** — Módulos de alto nível MUST depender de abstrações, nunca de implementações concretas.

Justificativa: SOLID sustenta a evolução do sistema e é a base da Arquitetura Hexagonal.

### III. Arquitetura Hexagonal (Ports and Adapters)
A aplicação MUST adotar a Arquitetura Hexagonal. O núcleo de negócio é isolado do mundo externo
por portas (interfaces) e conectado às tecnologias por adaptadores. Toda comunicação entre o
núcleo e o exterior MUST passar por uma porta de entrada (driving) ou de saída (driven).

Justificativa: permite trocar frameworks, bancos e protocolos sem alterar regras de negócio e
facilita testes isolados do núcleo.

### IV. Regra de Dependência e Isolamento do Core
- As dependências MUST apontar sempre para dentro: `adapters` → `application`; `config` → ambos.
- O pacote `application` MUST NOT importar `adapters`, frameworks, drivers de banco, SDKs de
  infraestrutura ou qualquer biblioteca de tecnologia externa.
- O `domain` MUST NOT depender de `use cases`, portas ou adaptadores.
- Adaptadores MUST NOT conter regra de negócio; apenas traduzem dados e delegam ao core.
- A injeção de dependências e a montagem (wiring) MUST ocorrer exclusivamente em `config`.

Justificativa: preserva a testabilidade e a independência do core de negócio.

### V. Idioma: Documentação em Português do Brasil, Código em Inglês
- Toda documentação (specs, planos, tarefas, README, ADRs, docs de API, mensagens de PR/commit
  descritivas) MUST ser escrita em Português do Brasil.
- Todo código-fonte MUST ser escrito em inglês: nomes de classes, métodos, variáveis, pacotes,
  arquivos, constantes, testes e comentários de código.
- Termos de domínio MUST ter um equivalente em inglês consistente e usado de forma uniforme no código.

Justificativa: a documentação em pt-BR dá clareza à equipe; o código em inglês segue as
boas práticas e convenções do ecossistema.

## Estrutura de Pacotes

A organização do código MUST seguir três pacotes de topo:

- **`application`** — core da aplicação, contendo:
  - `domain`: entidades, objetos de valor, serviços e regras de negócio puras;
  - `usecases`: orquestração dos casos de uso, implementando as portas de entrada;
  - `ports`: interfaces de entrada (`ports.in`, acionadas pelo exterior) e de saída
    (`ports.out`, requeridas pelo core para acessar o exterior).
- **`adapters`** — adaptadores de entrada (ex.: API REST, CLI, mensageria) e de saída
  (ex.: persistência, clientes HTTP, filas) que implementam ou consomem as portas.
- **`config`** — todas as configurações da aplicação: injeção de dependências, propriedades,
  beans, segurança e demais ajustes de infraestrutura.

Novos pacotes de topo MUST ser justificados em plano e aprovados via processo de governança.

## Fluxo de Desenvolvimento e Qualidade

- Todo PR/revisão MUST verificar conformidade com esta constituição, incluindo a regra de dependência.
- Casos de uso e domínio MUST ter testes unitários sem dependência de infraestrutura; adaptadores
  MUST ter testes de integração/contrato contra suas portas.
- Violações de princípios MUST ser justificadas por escrito na seção de complexidade do plano
  (Complexity Tracking) e aprovadas na revisão.
- Specs, planos e tarefas gerados pelo Spec Kit MUST estar em Português do Brasil.

## Governance

Esta constituição prevalece sobre quaisquer outras práticas do projeto.

- **Emendas**: MUST ser propostas por PR, com justificativa, descrição do impacto e plano de
  migração quando aplicável, e aprovadas por pelo menos um mantenedor.
- **Versionamento** (semântico): MAJOR para remoção ou redefinição incompatível de princípios;
  MINOR para novo princípio/seção ou expansão material; PATCH para esclarecimentos e correções de texto.
- **Conformidade**: toda revisão de código e plano MUST checar aderência; complexidade adicional
  MUST ser justificada.
- **Orientação em tempo de execução**: usar os artefatos do Spec Kit (`spec.md`, `plan.md`,
  `tasks.md`) como guia, sempre alinhados a esta constituição.

**Version**: 1.0.0 | **Ratified**: 2026-12-22 | **Last Amended**: 2026-12-22
