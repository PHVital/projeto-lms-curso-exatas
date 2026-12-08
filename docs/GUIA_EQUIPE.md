# Guia da Equipe — Continuação em Paralelo (Fases 4, 5 e 6)

Este guia registra o estado verificado do **Monólito Modular (Fase 4)** na branch `main`, explicita as regras de fronteira e entrega o mapa exato de arquivos para os colegas continuarem em paralelo nas **Fases 5 e 6** e no **TDD final**.

---

## 1. O que Já Está Pronto e Verificado (Fase 4)

- **Backend Monólito Modular (`monolito/`):** 5 módulos isolados (`gestaoacademica`, `curadoria`, `execucao`, `correcao`, `analytics`) com PostgreSQL via Docker Compose e Swagger UI em `/swagger-ui.html`.
- **Testes automatizados (`mvn -f monolito/pom.xml clean verify`):** **17/17 testes passando** sem dependência de banco de dados.
- **Cobertura JaCoCo (`execucao.domain` + `execucao.application`):** **89,53%** das linhas cobertas (`248 / 277`), acima do mínimo de 70%.
- **Docker Compose (`docker compose config --quiet`):** válido (`exit code 0`), já com o template comentado para `postgres-execucao` e `execucao-avaliacoes-service`.
- **Documentação e diagramas base (`docs/BASE_TDD.md`):** Context Map (Fase 1), diagrama detalhado de Clean Architecture (Fase 2), contratos REST + JSONs reais (API First), diagrama do Monólito Modular ("Antes da Extração"), diagrama de sequência ponta a ponta, tabela Implementado vs. Dummy e diagrama alvo da Fase 5 ("Depois da Extração").

---

## 2. Regras de Fronteira do Monólito Modular

Para garantir que a extração da Fase 5 aconteça sem quebrar `curadoria` nem `correcao`, o projeto segue 4 regras verificadas automaticamente pelo teste `ModuleBoundaryArchitectureTest`:

1. Cada _Bounded Context_ fica em um pacote de primeiro nível dentro de `br.edu.ifsp.lms`.
2. Um módulo só pode importar outro módulo pelo pacote público `<outroModulo>.api.*` (`ExecucaoAvaliacaoPort`, `CuradoriaSimuladoPort`, `GestaoAcademicaPort`).
3. Nenhum módulo acessa `entity`, `repository`, `service`, `domain`, `application` ou `infrastructure` de outro módulo.
4. Não existem relacionamentos JPA (`@ManyToOne`, `@OneToMany`) entre módulos diferentes; toda referência entre contextos é feita apenas por `UUID`.

---

## 3. Versionamento e Branching (Fase 4 -> Fase 5)

A base do **Monólito Modular (Fase 4)** está publicada na branch `main` e marcada com a tag **`monolito-modular`** para permitir comparar o estado antes e depois da extração.

- Para trabalhar nas próximas fases em branches separadas (ou criar a branch opcional `projeto-final` citada no enunciado):

```bash
git pull origin main
git checkout -b projeto-final   # opcional, caso a equipe entregue nessa branch
```

---

## 4. Mapa Exato de Arquivos para a Extração (Fase 5 — Frente A)

| Ação            | Origem / Destino                               | Pacotes e Classes                                                                                                                                                                                                   |
| :-------------- | :--------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Copiar**      | `monolito/` → `execucao-avaliacoes-service/`   | `br.edu.ifsp.lms.execucao.api.*`, `.domain.*`, `.application.*`, `.infrastructure.*`, `GlobalExceptionHandler`, `OpenApiConfig` e os testes de `execucao`                                                           |
| **Manter**      | `monolito/`                                    | `br.edu.ifsp.lms.execucao.api.*` (`ExecucaoAvaliacaoPort` e seus DTOs: `DisponibilizarSimuladoCommand`, `SimuladoDisponibilizadoDto`, `TentativaParaCorrecaoDto`, etc.)                                             |
| **Remover**     | `monolito/`                                    | `br.edu.ifsp.lms.execucao.domain.*`, `.application.*` e `.infrastructure.*` (incluindo `ExecucaoAvaliacaoLocalFacade`, entidades/repositórios JPA de `exec_*` e `ExecucaoAvaliacaoController`)                      |
| **Criar**       | `monolito/` (`execucao.infrastructure.client`) | Implementação HTTP da `ExecucaoAvaliacaoPort` usando **Spring `RestClient`** + **ACL** apontando para `EXECUCAO_SERVICE_URL` (`http://localhost:8081` local ou `http://execucao-avaliacoes-service:8081` no Docker) |
| **Não alterar** | `monolito/` (`curadoria` e `correcao`)         | `SimuladoCuradoriaService` e `CorrecaoSimuladoService` continuam injetando apenas `ExecucaoAvaliacaoPort`                                                                                                           |
| **Descomentar** | `docker-compose.yml`                           | Serviços `postgres-execucao` (porta `5433`), `execucao-avaliacoes-service` (porta `8081`), volume `pg_execucao_data` e variável `EXECUCAO_SERVICE_URL` no `monolito`                                                |

---

## 5. Divisão Paralela Recomendada (Frentes de Trabalho)

### Frente A — Extração do Microsserviço (Fase 5)

- Seguir o mapa da Seção 4 criando `execucao-avaliacoes-service/` (porta `8081`) e seu `Dockerfile`.
- Garantir que `SimuladoCuradoriaService` (`POST /api/curadoria/simulados`) e `CorrecaoSimuladoService` (`POST /api/correcao/tentativas/{tentativaId}/corrigir`) funcionem falando com o microsserviço via `RestClient`/ACL.
- Atualizar `ModuleBoundaryArchitectureTest` no monólito caso o novo cliente HTTP fique em `execucao.infrastructure.client`.

### Frente B — Revisão dos Diagramas e Montagem do TDD (Fases 1, 2 e 3)

- Os diagramas Mermaid base e todos os contratos JSON já estão prontos em `docs/BASE_TDD.md` (Context Map, Clean Architecture, Monólito Modular, Sequência e Arquitetura Alvo da Fase 5).
- Revisar/exportar os diagramas (ou manter em Mermaid/Draw.io caso queiram estilo visual customizado no PDF) e conferir se algum detalhe mudou após a Frente A implementar o `RestClient`/ACL.

### Frente C — Testes Distribuídos, Análise Crítica (Fase 6) e PDF Final

- Subir `docker compose up --build -d` com os 4 containers (`postgres-monolito`, `monolito`, `postgres-execucao`, `execucao-avaliacoes-service`) e validar o fluxo completo do `README.md`.
- Derrubar apenas `execucao-avaliacoes-service` (`docker compose stop execucao-avaliacoes-service`) durante uma chamada de publicação ou correção para capturar prints/logs reais da falha.
- Redigir o **Postmortem (Fase 6)** respondendo aos 5 tópicos (**Dados Compartilhados**, **Consistência de Dados**, **Acoplamento Síncrono**, **Service Discovery** e **Complexidade**) e gerar o **PDF final do TDD**.
