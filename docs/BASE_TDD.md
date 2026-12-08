# Base Técnica para o TDD (Technical Design Document)

Este documento consolida o que **já foi modelado, implementado e verificado** até a **Fase 4 (Monólito Modular)** no repositório, servindo como base pronta para que os colegas completem os resultados da **Fase 5 (Extração)**, a **Fase 6 (Postmortem)** e a diagramação final do **TDD em PDF**.

---

## 1. Fase 1 — DDD Estratégico e Context Map

### 1.1 Classificação dos Bounded Contexts

| Bounded Context | Pacote no Monólito | Classificação DDD | Papel e Responsabilidades |
| :--- | :--- | :--- | :--- |
| **Execução de Avaliações** | `br.edu.ifsp.lms.execucao` | **Core Domain** | Núcleo operacional do simulado: janela de aplicação, unicidade de tentativa ativa por aluno, salvamento parcial, validação de questões/alternativas, confirmação de questões em branco (HU 2.2) e expiração automática por prazo. **Alvo da extração na Fase 5.** |
| **Correção e Recomendação Pedagógica** | `br.edu.ifsp.lms.correcao` | **Core Domain** | Apuração da nota ponderada, percentual de acerto, faixas de feedback qualitativo (HU 3.2) e levantamento de tags erradas/em branco para recomendação de revisão. |
| **Autoria e Curadoria de Conteúdo** | `br.edu.ifsp.lms.curadoria` | **Supporting** | Cadastro de simulados com pesos, nota de corte, janela, validação de alternativas (HU 1.2), tags (HU 2.1) e soma dos pesos igual à nota máxima (HU 3.3), além da exposição do gabarito via porta pública. |
| **Analytics e Telemetria** | `br.edu.ifsp.lms.analytics` | **Supporting** | Evolução do aluno, top 3 dificuldades da turma e coleta de telemetria por questão (Dummy na Fase 4). |
| **Gestão Acadêmica e Identidade** | `br.edu.ifsp.lms.gestaoacademica` | **Generic** | Autenticação, perfis, catálogo de disciplinas e matrículas (Dummy na Fase 4). |

### 1.2 Context Map (Padrões DDD e Relacionamentos)

```mermaid
flowchart LR
    GA["Gestão Acadêmica e Identidade (Generic)"]
    CUR["Autoria e Curadoria (Supporting)"]
    EXE["Execução de Avaliações (Core - Extraível)"]
    COR["Correção e Recomendação (Core)"]
    ANA["Analytics e Telemetria (Supporting)"]

    GA -. "Customer/Supplier (Dummy: disciplinas e matrículas)" .-> CUR
    CUR -- "Customer/Supplier + OHS via ExecucaoAvaliacaoPort" --> EXE
    COR -- "Customer/Supplier + OHS via ExecucaoAvaliacaoPort (ACL na Fase 5)" --> EXE
    COR -- "Customer/Supplier via CuradoriaSimuladoPort" --> CUR
    EXE -. "Published Language futuro (eventos de tentativa)" .-> ANA
```

### 1.3 Justificativa de Acoplamento, Autonomia e Confirmação da Escolha

- **Onde há acoplamento forte (real):**
  1. `curadoria` → `execucao`: ao publicar um simulado, `SimuladoCuradoriaService` precisa propagar imediatamente a estrutura da avaliação (questões e alternativas **sem** o flag `correta`) para que alunos possam iniciar tentativas via `ExecucaoAvaliacaoPort.disponibilizarSimulado(...)`.
  2. `correcao` → `execucao` e `curadoria`: ao corrigir uma tentativa finalizada, `CorrecaoSimuladoService` depende do snapshot de respostas fornecido por `ExecucaoAvaliacaoPort.obterTentativaParaCorrecao(...)` e do gabarito ponderado fornecido por `CuradoriaSimuladoPort.obterGabarito(...)`.
- **Onde as equipes trabalham de forma independente:**
  - `gestaoacademica` e `analytics` permanecem desacoplados por interfaces (`GestaoAcademicaPort`) ou eventos futuros sem impactar o núcleo de prova.
  - A implementação interna de `execucao` (domínio, casos de uso e persistência JPA) evolui de forma independente atrás da interface pública `ExecucaoAvaliacaoPort`, permitindo extração física na Fase 5 sem reescrever `curadoria` nem `correcao`.
- **Confirmação do contexto a ser extraído:** **`Execução de Avaliações` (`execucao`)** atende integralmente ao critério do enunciado por sofrer maior carga concorrente durante janelas de avaliação e por ser chamado explicitamente por **dois** outros módulos (`curadoria` na publicação e `correcao` na apuração de resultados).

---

## 2. Fase 2 — Design Interno (`execucao`: Clean Architecture) e Contrato API First

### 2.1 Justificativa da Arquitetura Escolhida (Opção B — Clean Architecture)

Escolheu-se **Clean Architecture** para o contexto **`execucao`** porque ele concentra regras de negócio ricas e sensíveis a tempo e estado: validação de janela aberta, bloqueio de tentativa duplicada `INICIADA`, validação de pertencimento questão/alternativa, fluxo de confirmação para questões em branco (HU 2.2) e expiração ao vencer o prazo. Isolar `domain/` e `application/` de qualquer import de Spring ou PostgreSQL garante:

1. **Testabilidade pura em memória:** regras de negócio e casos de uso são validados com `RelogioGateway` controlável e gateways fake sem subir contexto Web ou banco de dados.
2. **Portabilidade direta para a Fase 5:** na extração do microsserviço, os pacotes `domain/`, `application/` e `infrastructure/` são movidos intactos para o novo projeto Spring Boot, preservando contratos e invariantes.

### 2.2 Diagrama de Clean Architecture e Regra de Dependência

```mermaid
flowchart TD
    subgraph Frameworks["Frameworks & Drivers (Spring Boot 3.4 / PostgreSQL)"]
        SPWEB["Spring MVC + Validation + OpenAPI"]
        SPJPA["Spring Data JPA + PostgreSQL Driver"]
    end

    subgraph Adapters["Interface Adapters (infrastructure)"]
        CTRL["ExecucaoAvaliacaoController & ExecucaoExceptionHandler"]
        FACADE["ExecucaoAvaliacaoLocalFacade (implements ExecucaoAvaliacaoPort)"]
        JPAA["SimuladoConfiguradoJpaAdapter & TentativaSimuladoJpaAdapter + Mappers"]
    end

    subgraph Application["Application / Use Cases (Zero Spring/JPA)"]
        PORT["ExecucaoAvaliacaoPort (api)"]
        UC["7 Use Cases: Disponibilizar, Iniciar, SalvarRespostas, Submeter, Consultar, Expirar, ObterParaCorrecao"]
        GW["Gateways: SimuladoConfiguradoGateway, TentativaSimuladoGateway, RelogioGateway"]
    end

    subgraph Domain["Domain / Entities (Zero Spring/JPA)"]
        ENT["SimuladoConfigurado, QuestaoSimulado, AlternativaSimulado, TentativaSimulado, RespostaAluno, StatusTentativa, ExecucaoDomainException"]
    end

    SPWEB --> CTRL
    CTRL --> FACADE
    CTRL --> UC
    FACADE -. "implements" .-> PORT
    FACADE --> UC
    SPJPA --> JPAA
    JPAA -. "implements" .-> GW
    UC --> GW
    UC --> ENT
```

> **Regra de Dependência:** as setas de dependência em tempo de compilação apontam sempre de fora para dentro (`Frameworks` → `Adapters` → `Application` → `Domain`). O pacote `execucao.domain` não conhece casos de uso, banco ou HTTP; o pacote `execucao.application` define apenas interfaces (`Gateway`) que `infrastructure` implementa. Essa restrição é validada automaticamente por `ModuleBoundaryArchitectureTest`.

### 2.3 Contrato da Interface Pública (`ExecucaoAvaliacaoPort`)

Localizada em `br.edu.ifsp.lms.execucao.api.ExecucaoAvaliacaoPort` (mantida no monólito mesmo após a extração na Fase 5):

```java
public interface ExecucaoAvaliacaoPort {
    SimuladoDisponibilizadoDto disponibilizarSimulado(DisponibilizarSimuladoCommand command);
    TentativaParaCorrecaoDto obterTentativaParaCorrecao(UUID tentativaId);
    boolean possuiTentativasEmAndamento(UUID simuladoId);
}
```

### 2.4 Contrato REST API First (`/api/execucao`)

| Verbo e Endpoint | Códigos HTTP | Descrição |
| :--- | :--- | :--- |
| `POST /api/execucao/simulados` | `201`, `422` | Disponibiliza simulado (sem gabarito) na base de execução |
| `GET /api/execucao/simulados/{simuladoId}/tentativas-em-andamento` | `200` | Verifica se há tentativa com status `INICIADA` para o simulado |
| `POST /api/execucao/simulados/{simuladoId}/tentativas` | `201`, `400`, `404`, `409`, `422` | Inicia tentativa do aluno respeitando janela e unicidade |
| `PUT /api/execucao/tentativas/{tentativaId}/respostas` | `200`, `400`, `404`, `409`, `422` | Registra/atualiza respostas dentro do prazo |
| `POST /api/execucao/tentativas/{tentativaId}/submeter` | `200`, `404`, `409`, `422` | Submete tentativa (retorna `422` se houver questões em branco sem confirmação) |
| `GET /api/execucao/tentativas/{tentativaId}` | `200`, `404` | Consulta estado e respostas registradas da tentativa |
| `GET /api/execucao/tentativas/{tentativaId}/para-correcao` | `200`, `404`, `409` | Fornece respostas de tentativa finalizada (`SUBMETIDA`/`EXPIRADA`) |
| `POST /api/execucao/tentativas/expirar` | `200` | Expira em lote tentativas `INICIADA` cujo `prazoLimite` venceu |

### 2.5 Exemplos de Payloads JSON (Contratos Reais)

#### 1) Disponibilizar simulado — `POST /api/execucao/simulados` (`201 Created`)
Entrada (`DisponibilizarSimuladoCommand`):
```json
{
  "simuladoId": "10000000-0000-0000-0000-000000000001",
  "disciplinaId": "44444444-4444-4444-4444-444444444401",
  "titulo": "Simulado Cálculo I",
  "janelaInicio": "2026-12-01T10:00:00Z",
  "janelaFim": "2026-12-20T23:59:59Z",
  "questoes": [
    {
      "questaoId": "20000000-0000-0000-0000-000000000001",
      "enunciado": "Qual a derivada de x^2?",
      "alternativas": [
        { "alternativaId": "30000000-0000-0000-0000-000000000001", "texto": "2x" },
        { "alternativaId": "30000000-0000-0000-0000-000000000002", "texto": "x" }
      ]
    }
  ]
}
```
Saída (`SimuladoDisponibilizadoDto`):
```json
{
  "simuladoId": "10000000-0000-0000-0000-000000000001",
  "disciplinaId": "44444444-4444-4444-4444-444444444401",
  "titulo": "Simulado Cálculo I",
  "janelaInicio": "2026-12-01T10:00:00Z",
  "janelaFim": "2026-12-20T23:59:59Z",
  "totalQuestoes": 1
}
```

#### 2) Iniciar tentativa — `POST /api/execucao/simulados/{simuladoId}/tentativas` (`201 Created`)
Entrada (`IniciarTentativaRequest`):
```json
{ "alunoId": "55555555-5555-5555-5555-555555555501" }
```
Saída (`TentativaResponse`):
```json
{
  "tentativaId": "60000000-0000-0000-0000-000000000001",
  "simuladoId": "10000000-0000-0000-0000-000000000001",
  "alunoId": "55555555-5555-5555-5555-555555555501",
  "status": "INICIADA",
  "iniciadaEm": "2026-12-08T13:00:00Z",
  "prazoLimite": "2026-12-20T23:59:59Z",
  "submetidaEm": null,
  "confirmadaComQuestoesEmBranco": false,
  "respostas": []
}
```

#### 3) Salvar respostas parciais — `PUT /api/execucao/tentativas/{tentativaId}/respostas` (`200 OK`)
Entrada (`SalvarRespostasRequest`):
```json
{
  "respostas": {
    "20000000-0000-0000-0000-000000000001": "30000000-0000-0000-0000-000000000001"
  }
}
```

#### 4) Submeter com questões em branco sem confirmação — `POST /api/execucao/tentativas/{tentativaId}/submeter` (`422 Unprocessable Entity`, HU 2.2)
Entrada (`SubmeterTentativaRequest`):
```json
{ "confirmarComQuestoesEmBranco": false }
```
Saída (`ExecucaoErrorResponse`):
```json
{
  "status": 422,
  "erro": "QUESTOES_EM_BRANCO",
  "mensagem": "Você deixou 1 questões em branco. Deseja enviar mesmo assim?",
  "questoesEmBranco": 1,
  "timestamp": "2026-12-08T13:05:00Z"
}
```
> Ao reenviar com `{ "confirmarComQuestoesEmBranco": true }`, retorna `200 OK` com `status: "SUBMETIDA"` e `confirmadaComQuestoesEmBranco: true`.

#### 5) Leitura para correção — `GET /api/execucao/tentativas/{tentativaId}/para-correcao` (`200 OK`)
Saída (`TentativaParaCorrecaoDto`):
```json
{
  "tentativaId": "60000000-0000-0000-0000-000000000001",
  "simuladoId": "10000000-0000-0000-0000-000000000001",
  "alunoId": "55555555-5555-5555-5555-555555555501",
  "status": "SUBMETIDA",
  "iniciadaEm": "2026-12-08T13:00:00Z",
  "submetidaEm": "2026-12-08T13:06:00Z",
  "confirmadaComQuestoesEmBranco": false,
  "respostas": [
    {
      "questaoId": "20000000-0000-0000-0000-000000000001",
      "alternativaId": "30000000-0000-0000-0000-000000000001"
    }
  ]
}
```

#### 6) Resposta da correção ponderada (HU 3.2) — `POST /api/correcao/tentativas/{tentativaId}/corrigir` (`200 OK`)
Saída (`CorrecaoTentativaResponse`):
```json
{
  "tentativaId": "60000000-0000-0000-0000-000000000001",
  "simuladoId": "10000000-0000-0000-0000-000000000001",
  "alunoId": "55555555-5555-5555-5555-555555555501",
  "statusTentativa": "SUBMETIDA",
  "notaObtida": 5.00,
  "notaMaxima": 10.00,
  "notaCorte": 6.00,
  "percentualAcerto": 50.00,
  "totalQuestoes": 2,
  "totalAcertos": 1,
  "totalEmBranco": 1,
  "classificacao": "ABAIXO_DO_ESPERADO",
  "mensagemFeedback": "Atenção. Seu desempenho ficou abaixo do esperado. Recomendamos focar na revisão dos conteúdos com maior índice de erro.",
  "tagsParaRevisao": ["Integrais"],
  "detalhesQuestoes": []
}
```

---

## 3. Fases 3 e 4 — Estrutura do Monólito Modular ("Antes da Extração")

### 3.1 Organização de Pacotes e Regras de Fronteira

```text
br.edu.ifsp.lms
├── config/                     # OpenApiConfig, GlobalExceptionHandler
├── gestaoacademica/            # Dummy + GestaoAcademicaPort
├── curadoria/                  # Implementado (simulados/gabarito) + Dummy (tags/materiais)
├── execucao/                   # Clean Architecture (api, domain, application, infrastructure)
├── correcao/                   # Implementado (correção ponderada) + Dummy (recomendações)
└── analytics/                  # Dummy (progresso, dificuldades, telemetria)
```

**Regras de fronteira implementadas e verificadas por `ModuleBoundaryArchitectureTest`:**
1. Cada Bounded Context ocupa um pacote próprio de primeiro nível em `br.edu.ifsp.lms`.
2. Comunicação entre módulos ocorre exclusivamente via interfaces públicas `<modulo>.api.*` (`ExecucaoAvaliacaoPort`, `CuradoriaSimuladoPort`, `GestaoAcademicaPort`).
3. Nenhum módulo importa `entity`, `repository`, `service`, `domain`, `application` ou `infrastructure` de outro módulo.
4. Não há relacionamento JPA (`@ManyToOne`, `@OneToMany`, FK) entre módulos: `cur_*` e `exec_*` referenciam entidades externas apenas por `UUID`.

### 3.2 Diagrama do Monólito Modular (Fase 4 — Antes da Extração)

```mermaid
flowchart LR
    subgraph Monolito["Monólito Modular Spring Boot (:8080)"]
        GA["gestaoacademica (Dummy)"]
        CUR["curadoria (SimuladoCuradoriaService)"]
        EP["ExecucaoAvaliacaoPort (execucao.api)"]
        CP["CuradoriaSimuladoPort (curadoria.api)"]
        FAC["ExecucaoAvaliacaoLocalFacade"]
        EXE["execucao (Domain + UseCases + JPA)"]
        COR["correcao (CorrecaoSimuladoService)"]
        ANA["analytics (Dummy)"]

        CUR --> EP
        EP --> FAC
        FAC --> EXE
        COR --> EP
        COR --> CP
        CP --> CUR
    end

    DB[("postgres-monolito (:5432) - tabelas cur_* e exec_* sem FK cruzada")]
    CUR --> DB
    EXE --> DB
```

### 3.3 Diagrama de Sequência do Fluxo Ponta a Ponta (Implementado)

```mermaid
sequenceDiagram
    actor Prof as Professor
    actor Aluno as Aluno
    participant CUR as curadoria (CuradoriaController / Service)
    participant PORT as ExecucaoAvaliacaoPort
    participant EXE as execucao (Controllers / UseCases)
    participant COR as correcao (CorrecaoController / Service)
    participant CPORT as CuradoriaSimuladoPort

    Prof->>CUR: POST /api/curadoria/simulados
    CUR->>CUR: Valida pesos (HU 3.3), alternativas (HU 1.2) e tags (HU 2.1)
    CUR->>PORT: disponibilizarSimulado(command sem gabarito)
    PORT->>EXE: DisponibilizarSimuladoUseCase
    EXE-->>CUR: SimuladoDisponibilizadoDto
    CUR-->>Prof: 201 Created

    Aluno->>EXE: POST /api/execucao/simulados/{simuladoId}/tentativas
    EXE-->>Aluno: 201 Created (INICIADA)
    Aluno->>EXE: PUT /api/execucao/tentativas/{tentativaId}/respostas
    EXE-->>Aluno: 200 OK
    Aluno->>EXE: POST /api/execucao/tentativas/{tentativaId}/submeter
    EXE-->>Aluno: 200 OK (SUBMETIDA)

    Aluno->>COR: POST /api/correcao/tentativas/{tentativaId}/corrigir
    COR->>PORT: obterTentativaParaCorrecao(tentativaId)
    PORT->>EXE: ObterTentativaParaCorrecaoUseCase
    EXE-->>COR: TentativaParaCorrecaoDto
    COR->>CPORT: obterGabarito(simuladoId)
    CPORT-->>COR: GabaritoSimuladoDto
    COR-->>Aluno: 200 OK (nota, percentual, feedback HU 3.2 e tagsParaRevisao)
```

### 3.4 Tabela Completa de Endpoints do Monólito (Implementado vs. Dummy)

| Módulo | Verbo e Rota | Classificação | Observação |
| :--- | :--- | :--- | :--- |
| `gestaoacademica` | `POST /api/academico/auth/login` | Dummy | Retorna perfil e token fictício |
| `gestaoacademica` | `GET /api/academico/disciplinas` | Dummy | Lista Cálculo I e Álgebra Linear |
| `gestaoacademica` | `POST /api/academico/disciplinas/{disciplinaId}/matriculas` | Dummy | Confirma matrícula fictícia |
| `curadoria` | `POST /api/curadoria/simulados` | **Implementado** | Valida regras, persiste em `cur_*` e chama `ExecucaoAvaliacaoPort` |
| `curadoria` | `GET /api/curadoria/simulados/{simuladoId}` | **Implementado** | Consulta simulado salvo em `cur_*` |
| `curadoria` | `GET /api/curadoria/tags` | Dummy | Lista tags de exemplo |
| `curadoria` | `POST /api/curadoria/tags` | Dummy | Ecoa nova tag |
| `curadoria` | `POST /api/curadoria/materiais` | Dummy | Ecoa material cadastrado |
| `execucao` | `POST /api/execucao/simulados` | **Implementado** | Disponibiliza simulado em `exec_*` |
| `execucao` | `GET /api/execucao/simulados/{simuladoId}/tentativas-em-andamento` | **Implementado** | Verifica tentativas `INICIADA` |
| `execucao` | `POST /api/execucao/simulados/{simuladoId}/tentativas` | **Implementado** | Inicia tentativa validando janela e unicidade |
| `execucao` | `PUT /api/execucao/tentativas/{tentativaId}/respostas` | **Implementado** | Registra respostas dentro do prazo |
| `execucao` | `POST /api/execucao/tentativas/{tentativaId}/submeter` | **Implementado** | Submete com validação HU 2.2 (questões em branco) |
| `execucao` | `GET /api/execucao/tentativas/{tentativaId}` | **Implementado** | Consulta tentativa |
| `execucao` | `GET /api/execucao/tentativas/{tentativaId}/para-correcao` | **Implementado** | Expõe respostas para `correcao` |
| `execucao` | `POST /api/execucao/tentativas/expirar` | **Implementado** | Expira em lote tentativas vencidas |
| `correcao` | `POST /api/correcao/tentativas/{tentativaId}/corrigir` | **Implementado** | Integra `execucao` + `curadoria` e aplica feedback HU 3.2 |
| `correcao` | `GET /api/correcao/recomendacoes` | Dummy | Recomendações por tag |
| `analytics` | `GET /api/analytics/alunos/{alunoId}/progresso` | Dummy | Evolução resumida do aluno |
| `analytics` | `GET /api/analytics/disciplinas/{disciplinaId}/dificuldades` | Dummy | Top 3 dificuldades da turma |
| `analytics` | `POST /api/analytics/telemetria/respostas` | Dummy | Recebe evento simulado de resposta (`202 Accepted`) |

---

## 4. Plano de Decomposição e Extração (Fases 5 e 6 — Para a Equipe Completar)

### 4.1 Roteiro Ordenado de Extração

1. Criar o novo projeto Spring Boot `execucao-avaliacoes-service/` na raiz do repositório (`SERVER_PORT=8081`).
2. Copiar os pacotes `execucao.domain`, `execucao.application`, `execucao.infrastructure` e os contratos de `execucao.api` para o novo serviço (reaproveitando os testes unitários e de controller de `execucao`).
3. Ativar `postgres-execucao` (porta `5433`) e `execucao-avaliacoes-service` (porta `8081`) no `docker-compose.yml`.
4. No `monolito/`, remover `execucao.domain`, `execucao.application` e `execucao.infrastructure` (incluindo `ExecucaoAvaliacaoLocalFacade`), mantendo apenas `execucao.api` (`ExecucaoAvaliacaoPort` e DTOs).
5. Criar no `monolito/` a nova implementação de `ExecucaoAvaliacaoPort` usando **Spring `RestClient`** + **Camada Anticorrupção (ACL)** consumindo `EXECUCAO_SERVICE_URL`.

### 4.2 Integração e Posicionamento da Camada Anticorrupção (ACL)

- **Integração escolhida para a primeira extração:** **REST síncrono via `RestClient`**, mantendo exatamente o mesmo contrato HTTP definido na Seção 2.4. *(Observação para o TDD: em uma evolução futura, `curadoria → execucao` pode migrar para mensageria assíncrona, reduzindo o acoplamento temporal na publicação).*
- **Onde fica a ACL:** dentro de `monolito/src/main/java/br/edu/ifsp/lms/execucao/infrastructure/client/` (implementando `ExecucaoAvaliacaoPort`). A ACL traduz payloads externos, timeouts e erros HTTP (`404`, `409`, `422`, `5xx`) do serviço remoto para exceções/DTOs esperados pelo monólito, impedindo que alterações internas do microsserviço quebrem `curadoria` ou `correcao`.

### 4.3 Arquitetura Final da Fase 5 ("Depois da Extração")

```mermaid
flowchart LR
    subgraph Monolito["Monólito Modular (:8080)"]
        CUR["curadoria"] --> PORT["ExecucaoAvaliacaoPort"]
        COR["correcao"] --> PORT
        PORT --> ACL["RestClient + ACL (ExecucaoAvaliacaoHttpClient)"]
    end

    DB1[("postgres-monolito (:5432)")]
    CUR --> DB1

    subgraph Microsservico["execucao-avaliacoes-service (:8081)"]
        CTRL["ExecucaoAvaliacaoController"] --> UC["Clean Architecture (UseCases + Domain)"]
    end

    DB2[("postgres-execucao (:5433)")]
    UC --> DB2

    ACL -- "HTTP / JSON (EXECUCAO_SERVICE_URL)" --> CTRL
```

### 4.4 Checklist do que Falta para os Colegas Completarem no TDD Final

- [ ] **Evidências reais da Fase 5:** prints/logs das requisições funcionando com os 2 serviços (`monolito` :8080 + `execucao-avaliacoes-service` :8081) e os 2 bancos PostgreSQL via `docker compose up --build -d`.
- [ ] **Simulação de falha e Postmortem (Fase 6):** derrubar `execucao-avaliacoes-service` durante publicação/correção, registrar o erro real observado e redigir os 5 tópicos obrigatórios (**Dados Compartilhados**, **Consistência de Dados**, **Acoplamento Síncrono**, **Service Discovery** e **Complexidade**).
- [ ] **Consolidação em PDF:** exportar/diagramar este material técnico junto com os resultados reais das Frentes A e C no PDF final entregue ao professor.
