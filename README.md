# Projeto LMS — Cursos de Ciências Exatas (APIs e Microsserviços)

Implementação da **Fase 4 (Monólito Modular)** do **Sistema de Gestão de Aprendizagem (LMS) para Ciências Exatas** em **Java 17 + Spring Boot 3.4.3 + Maven + PostgreSQL**, preparada para a extração do microsserviço **Execução de Avaliações** na Fase 5.

---

## Estrutura do Repositório

```text
projeto-lms-curso-exatas/
├── monolito/                  # Aplicação Spring Boot (Monólito Modular — Fase 4)
│   ├── src/main/java/br/edu/ifsp/lms/
│   │   ├── config/            # OpenAPI e GlobalExceptionHandler
│   │   ├── gestaoacademica/   # Gestão Acadêmica e Identidade (Dummy + Port)
│   │   ├── curadoria/         # Autoria e Curadoria (Publicação/Gabarito real + Dummy)
│   │   ├── execucao/          # Execução de Avaliações (Clean Architecture — alvo Fase 5)
│   │   ├── correcao/          # Correção e Recomendação (Correção real + Dummy)
│   │   └── analytics/         # Analytics e Telemetria (Dummy)
│   ├── src/test/java/br/edu/ifsp/lms/
│   ├── Dockerfile
│   └── pom.xml
├── docs/
│   ├── GUIA_EQUIPE.md         # Divisão paralela da equipe + checklist Fase 5 e Fase 6
│   └── BASE_TDD.md            # Referência técnica e contratos para o TDD final
└── docker-compose.yml         # PostgreSQL do monólito + container Spring Boot (+ template Fase 5)
```

---

## Como Subir e Testar o Projeto

### 1. Subir PostgreSQL + Monólito via Docker Compose

```bash
docker compose up --build -d
```

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

### 2. Rodar Testes e Verificação JaCoCo (sem precisar de banco externo)

```bash
mvn -f monolito/pom.xml clean verify
```

Resultado verificado após a implementação final:
- **17 testes automatizados passando** (`0` falhas, `0` erros, `0` pulados), cobrindo domínio, casos de uso, `@WebMvcTest`, serviços de integração e fronteiras entre módulos.
- **Cobertura JaCoCo (`execucao.domain` + `execucao.application`):** **89,53%** das linhas (`248 / 277`), acima do mínimo de 70% configurado no `pom.xml`.

---

## Fluxo Ponta a Ponta (`curl`)

```bash
# 1. Publicar simulado via Curadoria (propaga automaticamente para Execução)
curl -X POST http://localhost:8080/api/curadoria/simulados \
  -H "Content-Type: application/json" \
  -d '{
    "disciplinaId": "44444444-4444-4444-4444-444444444401",
    "titulo": "Simulado Derivadas e Integrais",
    "notaMaxima": 10.00,
    "notaCorte": 6.00,
    "questoes": [
      {
        "enunciado": "Qual a derivada de x^2?",
        "peso": 5.00,
        "tags": ["Derivadas"],
        "alternativas": [
          { "texto": "2x", "correta": true },
          { "texto": "x", "correta": false }
        ]
      },
      {
        "enunciado": "Qual a integral de 2x dx?",
        "peso": 5.00,
        "tags": ["Integrais"],
        "alternativas": [
          { "texto": "x^2 + C", "correta": true },
          { "texto": "2", "correta": false }
        ]
      }
    ]
  }'

# 2. Iniciar tentativa do aluno (substitua SIMULADO_ID)
curl -X POST http://localhost:8080/api/execucao/simulados/SIMULADO_ID/tentativas \
  -H "Content-Type: application/json" \
  -d '{ "alunoId": "55555555-5555-5555-5555-555555555501" }'

# 3. Salvar resposta de uma questão (substitua TENTATIVA_ID, QUESTAO_1_ID e ALT_CORRETA_1_ID)
curl -X PUT http://localhost:8080/api/execucao/tentativas/TENTATIVA_ID/respostas \
  -H "Content-Type: application/json" \
  -d '{ "respostas": { "QUESTAO_1_ID": "ALT_CORRETA_1_ID" } }'

# 4. Submeter sem confirmar questões em branco (retorna HTTP 422 com contagem)
curl -X POST http://localhost:8080/api/execucao/tentativas/TENTATIVA_ID/submeter \
  -H "Content-Type: application/json" \
  -d '{ "confirmarComQuestoesEmBranco": false }'

# 5. Submeter confirmando questões em branco (retorna HTTP 200 SUBMETIDA)
curl -X POST http://localhost:8080/api/execucao/tentativas/TENTATIVA_ID/submeter \
  -H "Content-Type: application/json" \
  -d '{ "confirmarComQuestoesEmBranco": true }'

# 6. Corrigir tentativa via Correção (retorna nota ponderada, feedback e tagsParaRevisao)
curl -X POST http://localhost:8080/api/correcao/tentativas/TENTATIVA_ID/corrigir
```

---

## Status Atual da Construção

- [x] **Passo 1:** Estrutura Maven, Docker Compose com PostgreSQL e documentação inicial
- [x] **Passo 2:** Módulo `execucao` em Clean Architecture (Domínio, Casos de Uso, JPA, REST e Fachada pública)
- [x] **Passo 3:** Fluxos de integração (`curadoria` → `execucao` e `correcao` → `execucao`) e módulos Dummy (`gestaoacademica`, `analytics`)
- [x] **Passo 4:** Testes automatizados sem banco, teste de fronteiras modulares e verificação JaCoCo (89,53%)
