# CLAUDE.md

Resumo da constituição do projeto (`.specify/memory/constitution.md`, versão 1.0.0).

## Princípios

1. **Clean Code** (inegociável).
2. **SOLID** (inegociável).
3. **Arquitetura Hexagonal** (portas e adaptadores).
4. **Regra de dependência e isolamento do core**: as dependências apontam para dentro, o `application` não importa `adapters` nem frameworks, e a montagem fica só em `config`.
5. **Documentação em pt-BR e código-fonte em inglês.**

## Seções adicionadas

- **Estrutura de Pacotes:**
  - `application` contém `domain`, `usecases` e `ports`, com `ports.in` e `ports.out`.
  - `adapters` contém os adaptadores de entrada e de saída.
  - `config` contém todas as configurações.
- **Fluxo de Desenvolvimento e Qualidade:** inclui os requisitos de testes e a verificação de conformidade nas revisões.
- **Governança:** emendas por PR com aprovação de um mantenedor, versionamento semântico e revisão de conformidade.

## Pontos para conferir

- O nome do projeto foi inferido do diretório ("Curso SDD"). Trocar se o nome real for outro.
- Detalhes acrescentados que não vieram do pedido original:
  - os nomes `usecases` e `ports.in`/`ports.out`;
  - a exigência de testes unitários no core e de testes de integração nos adaptadores;
  - a aprovação por pelo menos um mantenedor nas emendas.
- O relatório de impacto (Sync Impact Report) está como comentário no topo da constituição. Remover antes do commit.
