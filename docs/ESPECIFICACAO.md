# CARTEIRA WEB — ESPECIFICAÇÃO TÉCNICA E PROMPT DE EXECUÇÃO (GitHub Copilot Agent)

Fonte funcional: planilha `Gastos-Ganhos-2027-matheus.xlsx` (abas Dashboard Anual, Orçamento Mensal, Lançamentos, Carteiras e Cartões, Configurações), script Google Apps Script (`onOpen`, `onEdit`) e `Prompt-Carteira-Web.docx`.
Quando o .docx e a planilha divergem, a decisão já está tomada neste documento (seções 3 e 8). Todos os valores numéricos foram recalculados a partir da planilha e conferidos contra os valores que a própria planilha calculou.

---

## 0. COMO VOCÊ DEVE TRABALHAR

1. Este documento é a única fonte de decisões. Não decida arquitetura, nomes, rotas nem regras por conta própria. Se algo faltar ou conflitar: PARE e faça UMA pergunta objetiva.
2. Execute SOMENTE a etapa pedida ("Execute a ETAPA N"). Cada etapa é uma fatia vertical de um módulo (backend + frontend + testes).
3. Dentro da etapa: (a) escreva primeiro os testes com os valores EXATOS da seção 11; (b) veja falharem; (c) implemente o mínimo; (d) veja passarem; (e) rode a suíte completa.
4. Comandos — backend: `mvnw.cmd test` (Windows) ou `./mvnw test`. Frontend: `cd frontend && npm test -- --watch=false && npm run build`.
5. Ao terminar, PARE e reporte: (1) arquivos criados/alterados; (2) resumo da saída dos testes (back e front); (3) desvios desta spec e o motivo; (4) dúvidas pendentes; (5) mensagem de commit sugerida (Conventional Commits, pt-BR). NÃO faça commit nem push.
6. Não adicione dependências além das desta spec. Não use `ng generate`: crie os arquivos manualmente conforme a seção 5.
7. Sem `TODO`/`FIXME`, sem código morto, sem comentários óbvios. Comente só regras de negócio, citando a origem: `// Planilha: Carteiras e Cartões!D5`.

---

## 1. REGRAS PERMANENTES  (a ETAPA 0 copia esta seção, sem o título, para `.github/copilot-instructions.md`)

1. Escopo: reproduzir a planilha + o script como aplicação Web (5 módulos: Dashboard Anual, Orçamento Mensal, Lançamentos, Carteiras e Cartões, Configurações). Nada além. FORA DE ESCOPO: integração bancária (Pluggy), Telegram/WhatsApp, IA, projeções, planejamento automatizado, gestão avançada de investimentos, importação de extratos, relatórios novos, patrimônio, metas, recorrências, exportação, multimoeda, refresh token, 2FA, e-mail.
2. Stack fixa. Back: Java 21, Spring Boot 3.5.16 (NÃO migrar para 4.x), Maven Wrapper, Spring Data JPA/Hibernate, Spring Security + JWT (jjwt 0.13.0), Bean Validation, Flyway, PostgreSQL (H2 só no perfil `teste`), JUnit 5. Front: Angular 22 (standalone, signals, zoneless, Reactive Forms), TypeScript, CSS puro, Chart.js 4.6.3, Vitest.
3. A planilha manda. Preserve comportamentos que pareçam estranhos (seção 8.8). Nunca "corrija" nada silenciosamente. Inconsistência nova → registre em `docs/INCONSISTENCIAS.md` e siga a planilha.
4. Dinheiro: sempre `BigDecimal` (escala 2, `RoundingMode.HALF_UP`) e `NUMERIC(14,2)`; nunca `double`/`float`. Frações/percentuais: `BigDecimal` escala 6. Divisão por zero → 0 (replica `IFERROR(...;0)`).
5. Datas: `LocalDate`, `YearMonth`, `Instant`. "Hoje" vem SEMPRE do `Clock` injetado (fuso `America/Sao_Paulo`); nunca `LocalDate.now()` sem `Clock`.
6. Todo cálculo de indicador acontece no backend. O frontend só formata e exibe.
7. Isolamento: o usuário vem SEMPRE do `SecurityContext` (`UsuarioAtual.id()`). Nenhum DTO possui `usuarioId`. Toda consulta filtra por `usuarioId`. Recurso de outro usuário → 404 (nunca 403).
8. Camadas: Controller (fino) → Service (regra, `@Transactional`) → Repository. Entidades JPA nunca saem em JSON: use records em `dto.in` (`...RequestDTO`) e `dto.out` (`...ResponseDTO`).
9. Erros via `GlobalExceptionHandler` com corpo JSON padronizado (9.3). Nunca vazar stacktrace/SQL.
10. Banco: migrations Flyway em `src/main/resources/db/migration` (pasta única, compatível com PostgreSQL e H2). `ddl-auto=validate`. NUNCA editar migration já commitada — criar nova versão.
11. Segredos nunca no repositório: `DB_PASSWORD` e `JWT_SECRET` por variável de ambiente.
12. Lombok só em entidades (`@Getter @Setter @NoArgsConstructor`); NUNCA `@Data`/`@EqualsAndHashCode` em entidade JPA.
13. Nomes de domínio em português (Lancamento, Categoria, Conta…); sufixos técnicos padrão (Controller, Service, Repository).
14. Toda regra de negócio tem teste com os valores da seção 11. Testes de integração: perfil `teste`, um usuário novo (e-mail aleatório) por teste, sem `@Transactional` no teste.
15. Frontend: sem biblioteca de UI nem de ícones; sem `any`; sem `zone.js`; estado em `signal`; textos em pt-BR; dinheiro `R$ 1.234,56`; datas `dd/MM/yyyy`.
16. Não faça commit nem push; sugira a mensagem.

---

## 2. DIAGNÓSTICO DO REPOSITÓRIO (estado em 2026-12-17)

Repositório `MatheusRoncalho/Portifolio_financeiro`, branch `master`, 1 commit ("first commit"). Contém só o esqueleto:

- `pom.xml` — Spring Boot 3.5.16 (parent), Java 21, groupId `com.roncalho`, artifactId `financial-portfolio`. Dependências já presentes: data-jpa, flyway-core, flyway-database-postgresql, h2 (runtime), web, validation, postgresql (runtime), lombok (optional + annotationProcessorPaths), springdoc-openapi-starter-webmvc-ui 2.8.9, security, jjwt-api/impl/jackson 0.11.5, starter-test.
- `.mvn/wrapper/maven-wrapper.properties` — Maven 3.10.2 (validação de POM mais estrita que a 3.9: mantenha o `pom.xml` sem warnings).
- `FinancialPortfolioApplication.java` e `FinancialPortfolioApplicationTests.java` (`contextLoads`), pacote `com.roncalho.financial_portfolio`.
- `application.properties` e `application-teste.properties`.

NÃO existem: entidades, repositories, services, controllers, configuração de segurança, migrations (nem `db/migration` nem `db/migration-h2`), frontend, `.gitignore`, README, CI.

Problemas a corrigir na ETAPA 0:
1. `spring.profiles.active=teste` fixo no `application.properties` → a aplicação sempre sobe em H2; a config do PostgreSQL nunca é usada.
2. O perfil `teste` aponta para `classpath:db/migration-h2` (inexistente) → Flyway não roda nada. Usa também `baseline-on-migrate` (perigoso) e `ddl-auto=none` (esconde divergência entidade × schema).
3. `app.jwtSecret` e a senha do banco (`1234`) estão versionados em repositório público.
4. Sem `.gitignore` (`target/` e `.idea/` iriam para o Git).
5. jjwt 0.11.5 → atualizar para 0.13.0 (API nova: `Jwts.parser().verifyWith(...)`, `parseSignedClaims`).
6. Spring Security no classpath sem configuração → todos os endpoints ficam atrás de Basic Auth com senha gerada.

PRESERVAR: groupId/artifactId, pacote raiz, Java 21, Spring Boot 3.5.16, Maven Wrapper, todas as dependências atuais (exceto a versão do jjwt), config do Lombok no `pom.xml`, `.gitattributes`.

---

## 3. DECISÕES DE ARQUITETURA (já tomadas — não rediscutir)

| # | Decisão | Motivo |
|---|---------|--------|
| D1 | Monorepo: backend na raiz (já existe), frontend em `frontend/`. | Não mover o que já existe. |
| D2 | Mês/Ano = `competencia` persistida (DATE, sempre dia 1) + `competencia_manual`. Calculada pela regra da planilha (8.2); o usuário pode informar manualmente; mudar o ciclo do cartão recalcula só as não manuais. | O .docx proíbe calcular só pela Data e exige poder informar; a planilha calcula por conta + ciclo do cartão. Atende os dois. |
| D3 | Orçamento = coluna `categorias.orcamento_mensal` (um valor por categoria, vale para todos os meses). | É assim na planilha (Orçamento!C10:C19). |
| D4 | Contas especiais por `funcao` (`CARTAO_CREDITO`, `INVESTIMENTOS`); regras usam a função, nunca o nome. | A planilha compara texto exato; renomear não pode quebrar regra. |
| D5 | Categorias têm `exibir_em_despesas`; as 10 primeiras = true, "Salário / Renda" e "Aportes / Investimentos" = false. | A planilha só lista 10 categorias nas tabelas/gráficos. |
| D6 | Dashboard e faturas filtram por ANO via `competencia`. Saldos de contas e "Sobra Mês Passado" usam todo o histórico (como a planilha). | Sistema não pode ficar preso a 2027. |
| D7 | Pasta única de migrations para PostgreSQL e H2 (`MODE=PostgreSQL`). Remove a ideia de `db/migration-h2`. | Evita drift entre dois conjuntos de SQL. |
| D8 | Auth: JWT HS256 stateless em `Authorization: Bearer`, expiração `app.jwtExpirationMs` (24h), BCrypt, sem cookies → CSRF desabilitado, token em `localStorage`, sem refresh/2FA na V1. | Pedido do .docx; mínimo seguro. |
| D9 | API sob `/api`, JSON, datas ISO `yyyy-MM-dd`, competência `yyyy-MM`. | Facilita proxy do Angular. |
| D10 | Exclusão física. Categoria/conta em uso → 409. | A planilha apaga linhas; FK protege integridade. |
| D11 | Chart.js direto, sem `ng2-charts` (que exigiria `@angular/cdk`). Reactive Forms. CSS puro com tokens. | Menos dependências. |
| D12 | Bean `Clock` (`app.timezone=America/Sao_Paulo`). | Testes determinísticos e fuso correto no agendador. |

---

## 4. PRÉ-REQUISITOS DO AMBIENTE (responsabilidade do usuário)

- JDK 21; PostgreSQL rodando em `localhost:5432` com o banco `db_financial_portfolio` criado.
- Node.js ≥ 22.22.3 (ou 24.15+/26) e npm ≥ 10 — exigência do Angular 22 (`@angular/cli` 22.3.2).
- Variáveis de ambiente (IntelliJ → Run/Debug Configuration): `DB_PASSWORD` e `JWT_SECRET` (base64 de ≥ 32 bytes; gerar com `openssl rand -base64 48`). Opcionais: `DB_URL`, `DB_USER`, `JWT_EXPIRATION_MS`, `CORS_ALLOWED_ORIGINS`.
- O segredo e a senha que estavam no repositório público devem ser considerados comprometidos: usar valores novos.

---

## 5. ESTRUTURA DE ARQUIVOS (criar/editar exatamente isto)

```text
(raiz do repo)
├── .github/copilot-instructions.md            [E0]  texto da seção 1
├── .gitignore                                 [E0]
├── README.md                                  [E0, E9]
├── docs/ESPECIFICACAO.md                      (este arquivo)   docs/INCONSISTENCIAS.md [E9]
├── pom.xml                                    [E0]  só jjwt → 0.13.0
├── src/main/resources/
│   ├── application.properties                 [E0]  (6.2)
│   ├── application-teste.properties           [E0]  (6.3)
│   ├── application-demo.properties            [E3]
│   └── db/migration/
│       ├── V1__usuarios_e_ciclo_cartao.sql    [E1]
│       ├── V2__categorias_e_contas.sql        [E1]
│       └── V3__lancamentos.sql                [E3]
├── src/main/java/com/roncalho/financial_portfolio/
│   ├── FinancialPortfolioApplication.java     (existe; adicionar @ConfigurationPropertiesScan)
│   ├── config/        AppProperties, ClockConfig, SchedulingConfig, OpenApiConfig
│   ├── security/      SecurityConfig, JwtService, JwtAuthenticationFilter, UsuarioAutenticado (record id,email),
│   │                  UsuarioAtual (@Component: Long id()), RestAuthenticationEntryPoint, RestAccessDeniedHandler
│   ├── model/         Usuario, ConfiguracaoCartao, Categoria, Conta, Lancamento
│   │   └── enums/     TipoMovimentacao, StatusLancamento, FuncaoConta, StatusFatura, SituacaoOrcamento
│   ├── repository/    UsuarioRepository, ConfiguracaoCartaoRepository, CategoriaRepository, ContaRepository,
│   │   │              LancamentoRepository (JpaRepository + JpaSpecificationExecutor), LancamentoSpecs
│   │   └── projection/ records de agregação (ex.: TotalMensalPorTipo, TotalContaPorTipo, SomaFaturaMes)
│   ├── service/       AuthService, UsuarioOnboardingService, ConfiguracoesService, CategoriaService, ContaService,
│   │                  ConfiguracaoCartaoService, CompetenciaCalculator, LancamentoService, ParcelamentoService,
│   │                  CarteiraService, FaturaService, DebitoAutomaticoService, OrcamentoService, DashboardService
│   ├── scheduler/     DebitoAutomaticoScheduler
│   ├── controller/    AuthController, ConfiguracoesController, CategoriaController, ContaController, CartaoController,
│   │                  LancamentoController, CarteiraController, OrcamentoController, DashboardController
│   ├── dto/in/        *RequestDTO (records)        dto/out/  *ResponseDTO (records) + ErroResponseDTO, PaginaResponseDTO<T>
│   ├── exceptions/    RecursoNaoEncontradoException, RegraDeNegocioException, ConflitoException, GlobalExceptionHandler
│   ├── util/          Dinheiro (ZERO escala 2; escala()), Razao (dividir → fração escala 6, 0 se divisor = 0)
│   └── demo/          DadosPlanilhaLoader, DemoDataRunner (@Profile("demo"))
├── src/test/java/com/roncalho/financial_portfolio/
│   ├── support/       IntegracaoBase (@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("teste")), AuthTestSupport,
│   │                  RelogioDeTeste (@TestConfiguration, Clock fixo mutável, @Primary)
│   └── ... testes por IDs da seção 11
└── frontend/
    ├── package.json, angular.json (+ proxyConfig), proxy.conf.json, tsconfig*.json
    └── src/
        ├── index.html (lang="pt-BR"), main.ts, styles.css (tokens + base)
        └── app/
            ├── app.ts / app.html / app.css, app.config.ts, app.routes.ts
            ├── core/      api.config.ts, locale.ts
            │   ├── auth/      auth.service.ts, auth.interceptor.ts, auth.guard.ts, visitante.guard.ts
            │   ├── http/      erro.interceptor.ts, api-error.ts
            │   ├── config/    configuracoes.service.ts  (cache em signal de GET /api/configuracoes)
            │   └── feedback/  toast.service.ts, toast-host.component.*, confirm.service.ts, confirm-dialog.component.*
            ├── shared/
            │   ├── models/    api.models.ts (interfaces = contrato 9.1), rotulos.ts
            │   ├── pipes/     competencia.pipe.ts ("2027-03" → "03/2027")
            │   └── ui/        indicadores.component.*, badge.component.*, barra-progresso.component.*, mes-ano-seletor.component.*,
            │                  ano-seletor.component.*, grafico.component.*, ciclo-cartao-form.component.*, em-construcao.component.*
            └── features/
                ├── auth/            login.page.*, registro.page.*
                ├── dashboard/       dashboard.page.*, dashboard.service.ts, dashboard.charts.ts
                ├── orcamento/       orcamento.page.*, orcamento.service.ts
                ├── lancamentos/     lancamentos.page.*, lancamento-form.component.*, lancamentos.service.ts
                ├── carteiras/       carteiras.page.*, carteiras.service.ts
                └── configuracoes/   configuracoes.page.*
```

Convenção de arquivos Angular: `nome.page.ts|html|css` (rota) e `nome.component.ts|html|css` (reutilizável); classes `NomePage` / `NomeComponent`; serviços `nome.service.ts`.

---

## 6. CONFIGURAÇÃO E DEPENDÊNCIAS

### 6.1 `pom.xml` — única alteração
Trocar a versão das três dependências jjwt para `0.13.0` (`jjwt-api` compile; `jjwt-impl` e `jjwt-jackson` runtime). Nada mais muda.

### 6.2 `src/main/resources/application.properties` (substituir)
```properties
spring.application.name=financial-portfolio
server.port=8080

# Banco (PostgreSQL) — nada sensível versionado
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/db_financial_portfolio}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.jdbc.time_zone=UTC

spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

# JSON / Web
spring.jackson.generator.write-bigdecimal-as-plain=true
spring.jackson.deserialization.fail-on-unknown-properties=true
spring.web.locale=pt_BR
spring.web.locale-resolver=fixed
spring.data.web.pageable.default-page-size=50
spring.data.web.pageable.max-page-size=200

# Aplicação
app.jwtSecret=${JWT_SECRET}
app.jwtExpirationMs=${JWT_EXPIRATION_MS:86400000}
app.timezone=America/Sao_Paulo
app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:4200}
app.debito-automatico.habilitado=true
app.debito-automatico.cron=0 5 0 * * *
```
(Sem `spring.profiles.active`. Sem default para `DB_PASSWORD` e `JWT_SECRET`: a aplicação deve falhar ao subir se faltarem.)

### 6.3 `src/main/resources/application-teste.properties` (substituir)
```properties
spring.datasource.url=jdbc:h2:mem:carteira;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=validate
spring.flyway.locations=classpath:db/migration

# SOMENTE TESTES (base64 de 48 bytes) — nunca usar fora do perfil teste
app.jwtSecret=Y2FydGVpcmEtd2ViOjpzZWdyZWRvLXNvbWVudGUtcGFyYS10ZXN0ZXM6Om5hby11
app.debito-automatico.habilitado=false
```
(Removidos: `database-platform`, `baseline-on-migrate`, `baseline-version`, console H2.)

### 6.4 `.gitignore` (raiz)
```text
target/
.idea/
*.iml
*.log
.env
.env.*
!.env.example
HELP.md
.vscode/
frontend/node_modules/
frontend/dist/
frontend/.angular/
```

### 6.5 `AppProperties` (record `@ConfigurationProperties("app")`)
`String jwtSecret, long jwtExpirationMs, String timezone, Cors cors(List<String> allowedOrigins), DebitoAutomatico debitoAutomatico(boolean habilitado, String cron)`. `ClockConfig`: `Clock.system(ZoneId.of(props.timezone()))`. `JwtService` valida no `@PostConstruct` que o segredo decodifica de base64 e tem ≥ 32 bytes (senão falha na subida com mensagem clara).

---

## 7. MODELO DE DADOS

### 7.1 Migrations (SQL portável PostgreSQL/H2 — usar exatamente)

`V1__usuarios_e_ciclo_cartao.sql`
```sql
CREATE TABLE usuarios (
    id          BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    email       VARCHAR(254) NOT NULL,
    senha_hash  VARCHAR(100) NOT NULL,
    criado_em   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_usuarios_email UNIQUE (email)
);

CREATE TABLE configuracoes_cartao (
    usuario_id             BIGINT  NOT NULL PRIMARY KEY,
    dia_fechamento         INTEGER NOT NULL DEFAULT 30,
    dia_vencimento         INTEGER NOT NULL DEFAULT 6,
    dia_debito_automatico  INTEGER NOT NULL DEFAULT 6,
    CONSTRAINT fk_cfgcartao_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT ck_cfgcartao_fechamento CHECK (dia_fechamento BETWEEN 1 AND 31),
    CONSTRAINT ck_cfgcartao_vencimento CHECK (dia_vencimento BETWEEN 1 AND 31),
    CONSTRAINT ck_cfgcartao_debito CHECK (dia_debito_automatico BETWEEN 1 AND 31)
);
```

`V2__categorias_e_contas.sql`
```sql
CREATE TABLE categorias (
    id                  BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    usuario_id          BIGINT        NOT NULL,
    nome                VARCHAR(60)   NOT NULL,
    exibir_em_despesas  BOOLEAN       NOT NULL DEFAULT TRUE,
    orcamento_mensal    NUMERIC(14,2) NOT NULL DEFAULT 0,
    ordem               INTEGER       NOT NULL,
    CONSTRAINT fk_categorias_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT uk_categorias_usuario_nome UNIQUE (usuario_id, nome),
    CONSTRAINT uk_categorias_id_usuario UNIQUE (id, usuario_id),
    CONSTRAINT ck_categorias_orcamento CHECK (orcamento_mensal >= 0)
);

CREATE TABLE contas (
    id             BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    usuario_id     BIGINT        NOT NULL,
    nome           VARCHAR(60)   NOT NULL,
    funcao         VARCHAR(20),
    saldo_inicial  NUMERIC(14,2) NOT NULL DEFAULT 0,
    ordem          INTEGER       NOT NULL,
    CONSTRAINT fk_contas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT uk_contas_usuario_nome UNIQUE (usuario_id, nome),
    CONSTRAINT uk_contas_usuario_funcao UNIQUE (usuario_id, funcao),
    CONSTRAINT uk_contas_id_usuario UNIQUE (id, usuario_id),
    CONSTRAINT ck_contas_funcao CHECK (funcao IS NULL OR funcao IN ('CARTAO_CREDITO', 'INVESTIMENTOS'))
);
```
(`UNIQUE (usuario_id, funcao)` com `funcao` NULL permite várias contas comuns e garante no máximo 1 cartão e 1 "Investimentos" por usuário.)

`V3__lancamentos.sql`
```sql
CREATE TABLE lancamentos (
    id                  BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    usuario_id          BIGINT        NOT NULL,
    data_lancamento     DATE          NOT NULL,
    competencia         DATE          NOT NULL,
    competencia_manual  BOOLEAN       NOT NULL DEFAULT FALSE,
    tipo                VARCHAR(12)   NOT NULL,
    categoria_id        BIGINT        NOT NULL,
    descricao           VARCHAR(200)  NOT NULL,
    conta_id            BIGINT        NOT NULL,
    valor_previsto      NUMERIC(14,2) NOT NULL DEFAULT 0,
    valor_real          NUMERIC(14,2) NOT NULL DEFAULT 0,
    status              VARCHAR(16),
    parcela_numero      INTEGER,
    parcela_total       INTEGER,
    criado_em           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lanc_usuario   FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT fk_lanc_categoria FOREIGN KEY (categoria_id, usuario_id) REFERENCES categorias (id, usuario_id),
    CONSTRAINT fk_lanc_conta     FOREIGN KEY (conta_id, usuario_id)     REFERENCES contas (id, usuario_id),
    CONSTRAINT ck_lanc_tipo   CHECK (tipo IN ('RECEITA', 'DESPESA', 'INVESTIMENTO')),
    CONSTRAINT ck_lanc_status CHECK (status IS NULL OR status IN ('PAGO_RECEBIDO', 'PENDENTE', 'AGENDADO', 'RECEBIDO')),
    CONSTRAINT ck_lanc_valores CHECK (valor_previsto >= 0 AND valor_real >= 0),
    CONSTRAINT ck_lanc_competencia_dia1 CHECK (EXTRACT(DAY FROM competencia) = 1),
    CONSTRAINT ck_lanc_parcela CHECK (
        (parcela_numero IS NULL AND parcela_total IS NULL)
        OR (parcela_total BETWEEN 2 AND 120 AND parcela_numero BETWEEN 1 AND parcela_total))
);
CREATE INDEX ix_lanc_usuario_competencia ON lancamentos (usuario_id, competencia);
CREATE INDEX ix_lanc_usuario_data ON lancamentos (usuario_id, data_lancamento);
CREATE INDEX ix_lanc_categoria ON lancamentos (categoria_id);
CREATE INDEX ix_lanc_conta ON lancamentos (conta_id);
```
As FKs compostas `(categoria_id, usuario_id)` / `(conta_id, usuario_id)` garantem no BANCO que um lançamento nunca aponta para categoria/conta de outro usuário. O service ainda valida e responde 422 antes de chegar ao banco.

### 7.2 Mapeamento JPA
- `Usuario(id, nome, email, senhaHash, criadoEm:Instant)`.
- `ConfiguracaoCartao`: `@Id Long usuarioId` (coluna `usuario_id`, sem associação), `int diaFechamento, diaVencimento, diaDebitoAutomatico`.
- `Categoria(id, Long usuarioId, nome, boolean exibirEmDespesas, BigDecimal orcamentoMensal, int ordem)`.
- `Conta(id, Long usuarioId, nome, @Enumerated(STRING) FuncaoConta funcao /*null = comum*/, BigDecimal saldoInicial, int ordem)`.
- `Lancamento(id, Long usuarioId, @Column(name="data_lancamento") LocalDate data, LocalDate competencia /*dia 1*/, boolean competenciaManual, @Enumerated(STRING) TipoMovimentacao tipo, @ManyToOne(LAZY) Categoria categoria, String descricao, @ManyToOne(LAZY) Conta conta, BigDecimal valorPrevisto, BigDecimal valorReal, @Enumerated(STRING) StatusLancamento status /*nullable*/, Integer parcelaNumero, Integer parcelaTotal, Instant criadoEm, Instant atualizadoEm)`.
- Texto da parcela (DTO): `parcelaNumero == null` → `"Única"`, senão `"n/N"`.
- `usuarioId` é coluna simples (sem `@ManyToOne` para `Usuario`). `criadoEm/atualizadoEm` preenchidos nos services com `Instant.now(clock)`.
- Enums: `TipoMovimentacao{RECEITA,DESPESA,INVESTIMENTO}` (rótulos Receita/Despesa/Investimento); `StatusLancamento{PAGO_RECEBIDO,PENDENTE,AGENDADO,RECEBIDO}` (rótulos "Pago / Recebido", "Pendente", "Agendado", "Recebido"); `FuncaoConta{CARTAO_CREDITO,INVESTIMENTOS}`; `StatusFatura{SEM_LANCAMENTOS,EM_ABERTO,QUITADA}` (rótulos "Sem Lançamentos", "Em Aberto", "Quitada"); `SituacaoOrcamento{NORMAL,ATENCAO,ESTOURADO}`.

### 7.3 Dados iniciais por usuário (`UsuarioOnboardingService.provisionar`, na MESMA transação do cadastro)
- Categorias (ordem 1..12; `orcamento_mensal` = 0): Moradia, Alimentação, Transporte, Saúde, Educação, Lazer, Assinaturas, Compras, Impostos / Taxas, Outros Gastos (`exibirEmDespesas=true`); Salário / Renda, Aportes / Investimentos (`exibirEmDespesas=false`).
- Contas (ordem 1..5; `saldoInicial` = 0): Conta Principal (funcao null), VA/VR (null), Cartão de Crédito (`CARTAO_CREDITO`), Investimentos (`INVESTIMENTOS`), Dinheiro / Reserva (null).
- `ConfiguracaoCartao`: fechamento 30, vencimento 6, débito automático 6.

---

## 8. REGRAS DE NEGÓCIO E FÓRMULAS (planilha → código)

| Planilha | Regra | Onde | Seção |
|---|---|---|---|
| Lançamentos!C2 (fórmula matricial) | Mês/Ano automático | `CompetenciaCalculator` | 8.2 |
| Script `onEdit` | Parcelas 1/N | `ParcelamentoService` | 8.3 |
| Script `onOpen` | Débito automático | `DebitoAutomaticoService` + `DebitoAutomaticoScheduler` | 8.4 |
| Dashboard!B5:J5, B11:G23, I11:K20 + 2 gráficos | Indicadores, evolução, categorias | `DashboardService` | 8.5 |
| Orçamento!C4:G4, B10:G20, formatação condicional, SPARKLINE | Orçamento mensal | `OrcamentoService` | 8.6 |
| Carteiras!B5:F10 e B14:E26 | Saldos e faturas | `CarteiraService`, `FaturaService` | 8.7 |
| Configurações!B4:F15, I4:I6 | Listas e ciclo do cartão | `ConfiguracoesService`, `ConfiguracaoCartaoService` | 7.3 |

### 8.1 Convenções numéricas
- Soma vazia = `Dinheiro.ZERO` (escala 2). `Razao.dividir(num, den)` = `den.signum()==0 ? 0 (escala 6) : num.divide(den, 6, HALF_UP)`.
- `YearMonth` no domínio; no banco, DATE dia 1; no JSON, `"yyyy-MM"`.

### 8.2 Competência (Mês/Ano) — Lançamentos!C2
Fórmula da planilha (cada linha), com Fechamento = Configurações!I4 e Vencimento = Configurações!I5:
`SE(Data=""; ""; SE(Conta="Cartão de Crédito"; TEXTO(DATA(ANO(Data); MÊS(Data) + SE(DIA(Data) > Fechamento; 1; 0) + SE(Vencimento <= Fechamento; 1; 0); 1); "mm/aaaa"); TEXTO(Data; "mm/aaaa")))`

```java
// CompetenciaCalculator (puro, sem I/O)
public YearMonth calcular(LocalDate data, FuncaoConta funcaoConta, ConfiguracaoCartao ciclo) {
    YearMonth base = YearMonth.from(data);
    if (funcaoConta != FuncaoConta.CARTAO_CREDITO) return base;
    int deslocamento = (data.getDayOfMonth() > ciclo.getDiaFechamento() ? 1 : 0)
                     + (ciclo.getDiaVencimento() <= ciclo.getDiaFechamento() ? 1 : 0);
    return base.plusMonths(deslocamento);   // dezembro + 1 → janeiro do ano seguinte
}
```
Regras:
- `LancamentoRequestDTO.competencia == null` → automática (`competenciaManual=false`, calculada). Preenchida → manual (`competenciaManual=true`, vale o informado).
- Ao criar/atualizar com `competenciaManual=false`, recalcular sempre (mudou Data ou Conta).
- `PUT /api/cartao/config` recalcula, na mesma transação, a competência de TODOS os lançamentos do usuário em conta `CARTAO_CREDITO` com `competenciaManual=false` (a planilha recalcula tudo ao mudar o ciclo). Retorna `lancamentosRecalculados` = quantos tiveram a competência alterada.
- `GET /api/lancamentos/competencia-sugerida?data=&contaId=` devolve o cálculo (o frontend NUNCA duplica a regra).

### 8.3 Parcelamento automático — script `onEdit`
Dispara quando a parcela informada casa `^1/(\d+)$` com 2 ≤ N ≤ 120. Na criação (POST) e na atualização (PUT) APENAS se o valor de `parcela` mudou em relação ao anterior (o script só reage à edição da coluna Parcela).

```java
// ParcelamentoService.gerarParcelasFuturas(Lancamento primeira, ConfiguracaoCartao ciclo) → ResultadoParcelamento(int parcelasGeradas, String aviso)
if (primeira.getParcelaNumero() == null || primeira.getParcelaNumero() != 1) return new ResultadoParcelamento(0, null);
int total = primeira.getParcelaTotal();
LocalDate segunda = primeira.getData().plusMonths(1);
if (repo.existsByUsuarioIdAndDataAndDescricaoAndParcelaNumeroAndParcelaTotal(uid, segunda, primeira.getDescricao(), 2, total))
    return new ResultadoParcelamento(0, "As parcelas futuras deste lançamento já existem.");   // mesma checagem do script: (data, descrição, "2/N")
List<Lancamento> novas = new ArrayList<>();
for (int i = 2; i <= total; i++) {
    LocalDate data = primeira.getData().plusMonths(i - 1);      // SEMPRE a partir da data original: 31/01 → 28/02 → 31/03 → 30/04
    Lancamento p = primeira.copiaParaParcela();                  // tipo, categoria, descricao, conta, valorPrevisto, valorReal — SEM dividir valores
    p.setData(data); p.setParcela(i, total); p.setStatus(StatusLancamento.AGENDADO);
    if (primeira.isCompetenciaManual()) { p.setCompetencia(primeira.getCompetencia().plusMonths(i - 1)); p.setCompetenciaManual(true); }
    else { p.setCompetencia(calculadora.calcular(data, p.getConta().getFuncao(), ciclo).atDay(1)); p.setCompetenciaManual(false); }
    novas.add(p);
}
repo.saveAll(novas);
return new ResultadoParcelamento(total - 1, null);
```
Regras obrigatórias:
- Tudo na MESMA `@Transactional` de `LancamentoService.criar/atualizar`: ou grava a 1ª parcela + todas as futuras, ou nada.
- Antes de gerar, travar a linha do usuário (`@Lock(PESSIMISTIC_WRITE)` em `UsuarioRepository.travarPorId`) para serializar duas criações simultâneas do mesmo usuário (a checagem de duplicidade passa a valer sob concorrência).
- O status da 1ª parcela é o informado; as futuras nascem `AGENDADO`.
- Parcela fora do padrão (`1/1`, `1/121`, texto livre) → 422 com `fieldErrors[parcela]`: "Parcelamento aceita de 2 a 120 parcelas (ex.: 1/3)". `"2/3"` digitado manualmente é aceito (1 ≤ n ≤ N) e NÃO gera nada.
- Excluir uma parcela exclui só aquela linha (a planilha não amarra parcelas).
- Valor: cada parcela recebe o valor informado na 1ª (o usuário digita o valor DE CADA parcela).

### 8.4 Débito automático — script `onOpen` / `atualizarStatusCartaoAutomatico`
Regra do script: para lançamentos em "Cartão de Crédito" com status preenchido e ≠ "Pago / Recebido", se `hoje >= data(mêsAno, min(diaDebito, últimoDiaDoMês))`, status → "Pago / Recebido". SEM filtro de tipo.

Implementação equivalente em UMA atualização em massa (idempotente):
```java
// DebitoAutomaticoService
@Transactional
public int executarParaUsuario(Long usuarioId, LocalDate hoje) {
    ConfiguracaoCartao cfg = cfgRepo.findById(usuarioId).orElseThrow();
    YearMonth atual = YearMonth.from(hoje);
    int diaAjustado = Math.min(cfg.getDiaDebitoAutomatico(), atual.lengthOfMonth());
    YearMonth limite = hoje.getDayOfMonth() >= diaAjustado ? atual : atual.minusMonths(1);
    return lancamentoRepo.marcarCartaoComoPago(usuarioId, limite.atDay(1), Instant.now(clock));
}
```
```java
// LancamentoRepository
@Modifying @Query("""
  update Lancamento l set l.status = com...StatusLancamento.PAGO_RECEBIDO, l.atualizadoEm = :agora
  where l.usuarioId = :uid and l.status is not null and l.status <> com...StatusLancamento.PAGO_RECEBIDO
    and l.competencia <= :limite
    and l.conta.id in (select c.id from Conta c where c.usuarioId = :uid and c.funcao = com...FuncaoConta.CARTAO_CREDITO)""")
int marcarCartaoComoPago(@Param("uid") Long uid, @Param("limite") LocalDate limite, @Param("agora") Instant agora);
```
(Use o nome totalmente qualificado dos enums no JPQL.)
- `executarParaTodos(LocalDate hoje)`: percorre os ids de usuários; cada usuário em transação própria; falha de um é logada e não interrompe os demais; devolve o total.
- `DebitoAutomaticoScheduler` (`@ConditionalOnProperty(app.debito-automatico.habilitado=true)`): `@Scheduled(cron = "${app.debito-automatico.cron}", zone = "${app.timezone}")` e também em `ApplicationReadyEvent` (recupera execuções perdidas). Ambos usam `LocalDate.now(clock)`. `@EnableScheduling` em `SchedulingConfig`.
- Endpoint manual (equivale ao menu "💳 Automação → Atualizar Status do Cartão Agora"): `POST /api/cartao/debito-automatico/executar` → só o usuário logado → `{ "atualizados": n }`.
- Log (INFO) com quantidade por execução; nunca logar dados financeiros.

### 8.5 Dashboard Anual (`DashboardService.anual(int ano)`)
Escopo: lançamentos do usuário com `competencia` entre `ano-01-01` e `ano-12-01`. Valor usado: SEMPRE `valorReal`.
- Uma consulta agregada `(competencia, tipo, SUM(valorReal))` e uma por categoria (somente `DESPESA`).
- Indicadores (Dashboard!B5, D5, F5, H5, J5): `rendaTotal = Σ RECEITA`; `gastosTotais = Σ DESPESA`; `totalInvestido = Σ INVESTIMENTO`; `taxaPoupanca = Razao.dividir(renda − gastos, renda)`; `saldoLiquido = renda − gastos − investido`.
- Evolução mensal (B11:G23): SEMPRE 12 linhas (jan–dez, mesmo zeradas). `receitas`, `despesas`, `aportes` (= INVESTIMENTO), `saldoMes = receitas − despesas − aportes`, `saldoAcumulado` = acumulado a partir de ZERO em janeiro do ano (jan = saldo de jan; não herda ano anterior). `totaisAnuais`: somas das colunas; `saldoAcumulado` do total = acumulado de dezembro.
- Despesas por categoria (I11:K20): só categorias com `exibirEmDespesas=true`, ordenadas por `ordem`; `totalGasto = Σ DESPESA da categoria`; `percentual = Razao.dividir(totalGasto, Σ totalGasto das categorias LISTADAS)`.
- Gráficos usam os mesmos dados da resposta (10.3).

### 8.6 Orçamento Mensal (`OrcamentoService.mensal(YearMonth mes)`)
- `sobraMesPassado` (Orçamento!C4): Σ `valorReal` com SINAL (RECEITA +, DESPESA −, INVESTIMENTO −) de TODOS os lançamentos do usuário com `data < mes.atDay(1)` — critério pela DATA do lançamento (não pela competência), sem limite inferior, qualquer conta/status.
- `receitasMes`, `despesasRealizadas`, `investimentos` (D4, E4, F4): Σ `valorReal` por tipo com `competencia = mes.atDay(1)`.
- `saldoFinal` (G4) = `sobraMesPassado + receitasMes − despesasRealizadas − investimentos`.
- Linhas (B10:G19), só categorias `exibirEmDespesas=true` por `ordem`:
    - `orcamentoDefinido = categoria.orcamentoMensal`; `gastoRealizado = Σ DESPESA da categoria na competência`; `diferenca = orcamento − gasto`.
    - `percentualUtilizado = orcamento == 0 ? 0 : gasto/orcamento` (escala 6).
    - `situacao` (formatação condicional de F): se `orcamento == 0` → NORMAL; senão `gasto > orcamento` → ESTOURADO; senão `gasto × 5 >= orcamento × 4` (≥ 80%) → ATENCAO; senão NORMAL. (Comparar com `BigDecimal.compareTo`, sem arredondar; exatamente 100% = ATENCAO.)
    - `estourado = gasto > orcamento`. `progresso = max(orcamento, gasto) == 0 ? 0 : gasto / max(orcamento, gasto)` (SPARKLINE com `max = MAX(C;D)`; cor vermelha só quando `estourado`).
- `total` (linha 20): somas de orçamento, gasto, diferença; `percentualUtilizado`, `situacao`, `progresso`, `estourado` pelas MESMAS regras aplicadas aos totais.
- `definirOrcamento(categoriaId, valor)`: `valor >= 0`; grava em `categorias.orcamento_mensal`.

### 8.7 Carteiras e Cartões
Saldos (`CarteiraService.saldos()`, sem filtro de data/ano; usa só `status = PAGO_RECEBIDO`; uma consulta `(contaId, tipo, SUM(valorReal))`):
- `entradas` = Σ RECEITA pagas da conta + (se `conta.funcao == INVESTIMENTOS`) Σ INVESTIMENTO pagos da conta.
- `saidas` = Σ DESPESA pagas da conta.
- `saldoAtual = saldoInicial + entradas − saidas`. Linha "Total Geral" = soma de cada coluna. Ordem por `ordem`.

Faturas (`FaturaService.acompanhamento(int ano)`), conta = a de `funcao CARTAO_CREDITO`, 12 meses do ano por `competencia`:
- `valorPrevisto = Σ valorPrevisto` e `faturaRealizada = Σ valorReal` dos lançamentos DESPESA da conta cartão no mês.
- `status`: se `valorPrevisto + faturaRealizada == 0` → SEM_LANCAMENTOS; senão, se existir QUALQUER lançamento da conta cartão no mês (de qualquer tipo) com status PENDENTE ou AGENDADO → EM_ABERTO; senão QUITADA.
- `total` = Σ previsto e Σ realizada do ano.

### 8.8 Comportamentos da planilha que PARECEM erro — NÃO CORRIGIR (cada um tem teste)
| # | Comportamento | Origem | Teste |
|---|---|---|---|
| 1 | "Sobra Mês Passado" usa a Data; os demais cards usam Mês/Ano → compra de cartão com Data anterior ao mês e competência no mês entra duas vezes no Saldo Final | Orçamento!C4 | ORC-2 |
| 2 | Status "Recebido" não entra em saldos de contas (só "Pago / Recebido") | Carteiras!D5:E9 | CART-2 |
| 3 | Investimento só é entrada na conta `INVESTIMENTOS` e não debita a conta de origem; cartão fica negativo e pagar fatura não debita a Conta Principal | Carteiras!D5:E9 | CART-2 |
| 4 | Status da fatura: Pendente/Agendado contam de qualquer tipo; "Sem Lançamentos" quando previsto + realizado = 0 | Carteiras!E14:E25 | FAT-2 |
| 5 | Parcelas copiam os valores sem dividir | `onEdit` | PARC-1 |
| 6 | Competência calculada por parcela: no cartão com compra no dia 31 (ciclo 30/6) duas parcelas caem na mesma fatura e um mês fica sem parcela | Lançamentos!C2 | PARC-3 |
| 7 | % por categoria usa a soma das categorias LISTADAS como denominador; despesa em "Salário / Renda" ou "Aportes / Investimentos" entra em Gastos Totais mas não na tabela | Dashboard!K11:K20 | DASH-5 |
| 8 | Débito automático sem filtro de tipo e altera qualquer status não vazio e ≠ Pago | script | DEB-10 |
| 9 | `% Utilizado` = 0 quando o orçamento é 0 (IFERROR) | Orçamento!F10:F20 | ORC-5 |
| 10 | Barra vermelha só quando gasto > orçamento; o destaque amarelo (≥ 80%) é só na célula de % | Orçamento!G + CF | ORC-4, ORC-5 |
| 11 | Saldo acumulado do Dashboard recomeça em zero a cada janeiro | Dashboard!G11 | DASH-2 |

---

## 9. API REST

### 9.1 Contrato (TypeScript — o backend implementa como records; o front usa as mesmas interfaces)
```ts
type Data = string;          // "2027-02-15"
type Competencia = string;   // "2027-03"
type Dinheiro = number;      // 2 casas (BigDecimal no back, escrito como número simples)
type Fracao = number;        // escala 6: 0.571269 = 57,1269%
type Tipo = 'RECEITA' | 'DESPESA' | 'INVESTIMENTO';
type Status = 'PAGO_RECEBIDO' | 'PENDENTE' | 'AGENDADO' | 'RECEBIDO';
type Funcao = 'CARTAO_CREDITO' | 'INVESTIMENTOS';

// ---------- dto.in ----------
RegistroRequestDTO   { nome: string /*2..100*/; email: string /*formato e-mail, ≤254*/; senha: string /*8..72*/ }
LoginRequestDTO      { email: string; senha: string }
CategoriaRequestDTO  { nome: string /*1..60, trim*/; exibirEmDespesas: boolean }
ContaRequestDTO      { nome: string /*1..60, trim*/; saldoInicial: Dinheiro }
OrcamentoCategoriaRequestDTO { valor: Dinheiro /* >= 0 */ }
CicloCartaoRequestDTO { diaFechamento: number; diaVencimento: number; diaDebitoAutomatico: number /* cada um 1..31 */ }
LancamentoRequestDTO {
  data: Data;                      // obrigatório; 2000-01-01..2100-12-31
  tipo: Tipo;                      // obrigatório
  categoriaId: number;             // obrigatório (do usuário)
  descricao: string;               // obrigatório; trim; 1..200
  contaId: number;                 // obrigatório (do usuário)
  valorPrevisto: Dinheiro;         // obrigatório; >= 0; até 12 inteiros + 2 decimais
  valorReal: Dinheiro;             // idem
  status: Status | null;           // opcional
  parcela: string | null;          // null | "Única" | "n/N" (1<=n<=N, 2<=N<=120)
  competencia: Competencia | null; // null = automática; valor = manual (2000-01..2100-12)
}
// Filtro de GET /api/lancamentos (query): competencia?, tipo?, categoriaId?, contaId?, status?, q? (descrição contém, sem diferenciar maiúsculas),
//   page=0, size=50 (máx 200), sort=data,desc (padrão; permitidos: data, competencia, valorReal, valorPrevisto, id)

// ---------- dto.out ----------
UsuarioResponseDTO { id: number; nome: string; email: string }
AuthResponseDTO { token: string; tipo: 'Bearer'; expiraEm: string /*Instant ISO-8601*/; usuario: UsuarioResponseDTO }
OpcaoDTO { codigo: string; rotulo: string }
CategoriaResponseDTO { id: number; nome: string; exibirEmDespesas: boolean; orcamentoMensal: Dinheiro; ordem: number }
ContaResponseDTO { id: number; nome: string; funcao: Funcao | null; saldoInicial: Dinheiro; ordem: number }
CicloCartaoResponseDTO { diaFechamento: number; diaVencimento: number; diaDebitoAutomatico: number; lancamentosRecalculados: number /*0 no GET*/ }
ConfiguracoesResponseDTO { tipos: OpcaoDTO[]; status: OpcaoDTO[]; categorias: CategoriaResponseDTO[]; contas: ContaResponseDTO[]; cartao: CicloCartaoResponseDTO }
LancamentoResponseDTO {
  id: number; data: Data; competencia: Competencia; competenciaManual: boolean; tipo: Tipo;
  categoria: { id: number; nome: string }; descricao: string;
  conta: { id: number; nome: string; funcao: Funcao | null };
  valorPrevisto: Dinheiro; valorReal: Dinheiro; status: Status | null;
  parcela: string /*"Única" | "n/N"*/; parcelaNumero: number | null; parcelaTotal: number | null
}
LancamentoSalvoResponseDTO { lancamento: LancamentoResponseDTO; parcelasGeradas: number; aviso: string | null }
PaginaResponseDTO<T> { conteudo: T[]; pagina: number; tamanho: number; totalElementos: number; totalPaginas: number }
DebitoAutomaticoResponseDTO { atualizados: number }
SaldosContasResponseDTO { contas: { contaId: number; conta: string; funcao: Funcao | null; saldoInicial: Dinheiro; entradas: Dinheiro; saidas: Dinheiro; saldoAtual: Dinheiro }[];
                          total: { saldoInicial: Dinheiro; entradas: Dinheiro; saidas: Dinheiro; saldoAtual: Dinheiro } }
FaturasResponseDTO { ano: number; meses: { competencia: Competencia; valorPrevisto: Dinheiro; faturaRealizada: Dinheiro; status: 'SEM_LANCAMENTOS'|'EM_ABERTO'|'QUITADA' }[] /*12*/;
                     total: { valorPrevisto: Dinheiro; faturaRealizada: Dinheiro } }
OrcamentoResponseDTO {
  competencia: Competencia;
  resumo: { sobraMesPassado: Dinheiro; receitasMes: Dinheiro; despesasRealizadas: Dinheiro; investimentos: Dinheiro; saldoFinal: Dinheiro };
  categorias: { categoriaId: number; categoria: string; orcamentoDefinido: Dinheiro; gastoRealizado: Dinheiro; diferenca: Dinheiro;
                percentualUtilizado: Fracao; situacao: 'NORMAL'|'ATENCAO'|'ESTOURADO'; progresso: Fracao; estourado: boolean }[];
  total: { orcamentoDefinido: Dinheiro; gastoRealizado: Dinheiro; diferenca: Dinheiro; percentualUtilizado: Fracao; situacao: 'NORMAL'|'ATENCAO'|'ESTOURADO'; progresso: Fracao; estourado: boolean }
}
DashboardResponseDTO {
  ano: number;
  indicadores: { rendaTotal: Dinheiro; gastosTotais: Dinheiro; totalInvestido: Dinheiro; taxaPoupanca: Fracao; saldoLiquido: Dinheiro };
  evolucaoMensal: { competencia: Competencia; receitas: Dinheiro; despesas: Dinheiro; aportes: Dinheiro; saldoMes: Dinheiro; saldoAcumulado: Dinheiro }[] /*12*/;
  totaisAnuais: { receitas: Dinheiro; despesas: Dinheiro; aportes: Dinheiro; saldoMes: Dinheiro; saldoAcumulado: Dinheiro };
  despesasPorCategoria: { categoriaId: number; categoria: string; totalGasto: Dinheiro; percentual: Fracao }[]
}
ErroResponseDTO { timestamp: string; status: number; error: string; message: string; path: string; fieldErrors: { field: string; message: string }[] }
```

### 9.2 Endpoints (todos sob `/api`; exceto register/login, exigem `Authorization: Bearer <jwt>`)
| Rota | Entrada | Saída | Status |
|---|---|---|---|
| `POST /auth/register` | RegistroRequestDTO | AuthResponseDTO | 201; 400; 409 (e-mail já cadastrado) |
| `POST /auth/login` | LoginRequestDTO | AuthResponseDTO | 200; 400; 401 ("E-mail ou senha inválidos.") |
| `GET /auth/me` | — | UsuarioResponseDTO | 200; 401 |
| `GET /configuracoes` | — | ConfiguracoesResponseDTO | 200 |
| `GET /categorias` | — | CategoriaResponseDTO[] | 200 |
| `POST /categorias` | CategoriaRequestDTO | CategoriaResponseDTO | 201; 400; 409 |
| `PUT /categorias/{id}` | CategoriaRequestDTO | CategoriaResponseDTO | 200; 400; 404; 409 |
| `DELETE /categorias/{id}` | — | — | 204; 404; 409 (em uso) |
| `GET /contas` | — | ContaResponseDTO[] | 200 |
| `POST /contas` | ContaRequestDTO | ContaResponseDTO | 201; 400; 409 |
| `PUT /contas/{id}` | ContaRequestDTO | ContaResponseDTO | 200; 400; 404; 409 |
| `DELETE /contas/{id}` | — | — | 204; 404; 409 (em uso); 422 (conta especial) |
| `GET /cartao/config` | — | CicloCartaoResponseDTO | 200 |
| `PUT /cartao/config` | CicloCartaoRequestDTO | CicloCartaoResponseDTO | 200; 400 |
| `POST /cartao/debito-automatico/executar` | — | DebitoAutomaticoResponseDTO | 200 |
| `GET /lancamentos` | filtro + paginação | PaginaResponseDTO<LancamentoResponseDTO> | 200; 400 |
| `GET /lancamentos/{id}` | — | LancamentoResponseDTO | 200; 404 |
| `POST /lancamentos` | LancamentoRequestDTO | LancamentoSalvoResponseDTO | 201; 400; 422 |
| `PUT /lancamentos/{id}` | LancamentoRequestDTO | LancamentoSalvoResponseDTO | 200; 400; 404; 422 |
| `DELETE /lancamentos/{id}` | — | — | 204; 404 |
| `GET /lancamentos/competencia-sugerida?data=&contaId=` | query | `{ "competencia": "2027-03" }` | 200; 400; 404 |
| `GET /carteiras/saldos` | — | SaldosContasResponseDTO | 200 |
| `GET /carteiras/faturas?ano=` | query (padrão: ano atual) | FaturasResponseDTO | 200; 400 |
| `GET /orcamento?mes=yyyy-MM` | query (padrão: mês atual) | OrcamentoResponseDTO | 200; 400 |
| `PUT /orcamento/categorias/{categoriaId}` | OrcamentoCategoriaRequestDTO | CategoriaResponseDTO | 200; 400; 404 |
| `GET /dashboard?ano=` | query (padrão: ano atual) | DashboardResponseDTO | 200; 400 |

Exemplo — `POST /api/lancamentos` (Presente Natal em 3x no cartão):
```json
{ "data": "2027-02-15", "tipo": "DESPESA", "categoriaId": 8, "descricao": "Presente Natal", "contaId": 3,
  "valorPrevisto": 0.00, "valorReal": 53.30, "status": "AGENDADO", "parcela": "1/3", "competencia": null }
```
Resposta 201:
```json
{ "lancamento": { "id": 12, "data": "2027-02-15", "competencia": "2027-03", "competenciaManual": false, "tipo": "DESPESA",
    "categoria": { "id": 8, "nome": "Compras" }, "descricao": "Presente Natal",
    "conta": { "id": 3, "nome": "Cartão de Crédito", "funcao": "CARTAO_CREDITO" },
    "valorPrevisto": 0.00, "valorReal": 53.30, "status": "AGENDADO", "parcela": "1/3", "parcelaNumero": 1, "parcelaTotal": 3 },
  "parcelasGeradas": 2, "aviso": null }
```
Anos/meses fora de 2000–2100 → 400.

### 9.3 Erros (`GlobalExceptionHandler`)
- 400: Bean Validation (`MethodArgumentNotValidException` → `fieldErrors`), JSON inválido ou campo desconhecido (inclusive `usuarioId`), tipo de parâmetro inválido.
- 401: sem token/token inválido/expirado, credenciais erradas. 403: `AccessDeniedException`.
- 404: `RecursoNaoEncontradoException` (inclui recurso de outro usuário).
- 409: `ConflitoException` e `DataIntegrityViolationException` (nome duplicado, e-mail duplicado, item em uso).
- 422: `RegraDeNegocioException` (parcela inválida, categoria/conta de outro usuário, excluir conta especial).
- 500: mensagem genérica "Erro interno." (stacktrace só no log).
- Corpo = `ErroResponseDTO`. Mensagens em pt-BR.

### 9.4 Segurança
- `SecurityConfig`: `csrf` desabilitado; `cors` com `CorsConfigurationSource` a partir de `app.cors.allowed-origins` (métodos GET/POST/PUT/DELETE/OPTIONS; cabeçalhos Authorization, Content-Type; sem credenciais); sessão `STATELESS`; `permitAll`: `POST /api/auth/register`, `POST /api/auth/login`, `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`; `/api/**` autenticado; `anyRequest().denyAll()`; entry point (401) e access denied (403) em JSON; `JwtAuthenticationFilter` antes de `UsernamePasswordAuthenticationFilter`.
- `PasswordEncoder` = `BCryptPasswordEncoder`. No login, se o e-mail não existir, executar `matches` contra um hash falso (mesmo tempo de resposta). E-mail normalizado (trim + minúsculas).
- `JwtService` (jjwt 0.13): `Jwts.builder().subject(id).claim("email", ...).issuer("carteira-web").issuedAt(...).expiration(...).signWith(chave).compact()`; `Jwts.parser().verifyWith(chave).requireIssuer("carteira-web").build().parseSignedClaims(token)`. Chave: `Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret))`.
- O filtro coloca `UsuarioAutenticado(id, email)` no `SecurityContext`. Nunca logar token/senha.

---

## 10. FRONT-END (Angular 22)

### 10.1 Direção visual
Conceito: **"a planilha, só que melhor"** — as 5 abas viram 5 abas de navegação; fonte, paleta e cores de sinalização são as da própria planilha. Sem gradientes, sombras pesadas, ilustrações ou ícones: os números e as tabelas são o produto. Valores numéricos sempre à direita e com `font-variant-numeric: tabular-nums`.

Tokens (`styles.css`, `:root`):
```css
:root {
  --fonte: 'Roboto', system-ui, -apple-system, 'Segoe UI', sans-serif;
  --cor-primaria: #3C5F90;          /* cabeçalhos e ação principal — 6,5:1 com branco */
  --cor-primaria-escura: #224676;
  --cor-fundo: #F4F5F9;
  --cor-superficie: #FFFFFF;
  --cor-celula-destaque: #F8F8FF;   /* área de valor dos indicadores */
  --cor-total: #ECECF4;             /* linhas de total */
  --cor-borda: #D9DCE4;
  --cor-texto: #181C1F;
  --cor-texto-suave: #5F636A;       /* 6:1 sobre branco (o cinza da planilha, #74777E, dá só 4,5:1) */
  --sucesso-fundo: #D4F5E2;  --sucesso-texto: #003823;
  --alerta-fundo:  #FFF3CD;  --alerta-texto:  #5F1400;
  --perigo-fundo:  #FFE0E4;  --perigo-texto:  #670022;
  --info-fundo:    #D4E2FF;  --info-texto:    #224676;
  --barra-normal: #3D5F90;   --barra-estourada: #C0392B;
  --serie-receitas: #4472C4; --serie-despesas: #ED7D31; --serie-aportes: #A5A5A5;
  --raio: 6px;  --sombra: 0 2px 8px rgb(0 0 0 / .12);
}
```
Tipografia: Roboto 400/500/700 via `@fontsource/roboto` (imports `400.css`, `500.css`, `700.css` em `styles.css`; sem CDN). Escala: 12 (rótulos), 14 (tabelas/corpo), 16 (campos), 20 (títulos de seção), 24 (título da página), 28 (valor de indicador). Espaçamento em múltiplos de 4px. Bordas 1px `--cor-borda`.

### 10.2 Shell e navegação
- Barra superior: nome "Carteira Web" à esquerda; no centro as 5 abas (como as abas da planilha): "Dashboard Anual", "Orçamento Mensal", "Lançamentos", "Carteiras e Cartões", "Configurações"; à direita nome do usuário + botão "Sair". Aba ativa: fundo `--info-fundo`, texto `--info-texto`, peso 500 (espelha a célula de mês selecionado da planilha). Em < 640px as abas rolam horizontalmente.
- Rotas (lazy `loadComponent`): `/login`, `/registro` (`visitanteGuard`); `/dashboard`, `/orcamento`, `/lancamentos`, `/carteiras`, `/configuracoes` (`authGuard`); `''` → `/dashboard`; `**` → `/dashboard`. Na ETAPA 1 as 5 rotas apontam para `EmConstrucaoComponent`; cada etapa troca a sua.
- Conteúdo: `max-width: 1280px`, centralizado, padding 16px (24px ≥ 1024px).

### 10.3 Telas (títulos e rótulos EXATOS da planilha)
**Login / Registro**: cartão centralizado (largura 400px); e-mail, senha (+ nome no registro); botão primário; link para alternar. Erros: 401 → "E-mail ou senha inválidos."; 409 → "E-mail já cadastrado."; erros de campo sob o campo. Sem "esqueci a senha" (fora do escopo).

**Dashboard Anual** — `h1` "Dashboard Anual - Finanças Pessoais {ano}"; subtítulo "Visão consolidada de receitas, despesas, investimentos e evolução mensal."; seletor de ano (‹ 2027 ›, entre 2000 e 2100, padrão ano atual).
```text
[ Renda Total ][ Gastos Totais ][ Total Investido ][ Taxa de Poupança % ][ Saldo Líquido ]   ← 1 faixa com 5 células
[ Evolução Mensal - {ano}  (tabela 12 linhas + "Total Anual") ] [ Despesas por Categoria - {ano} (10 linhas) ]
[ Gráfico 1: colunas agrupadas                               ] [ Gráfico 2: barras horizontais              ]
```
- Indicadores: cada célula = faixa superior `--cor-primaria` com o rótulo (branco, 12px, 500) + valor (28px/700) em `--cor-celula-destaque`. Taxa com 1 casa (`57,1%`). Em < 640px: 2 colunas; "Saldo Líquido" ocupa a linha inteira.
- Tabela evolução: colunas "Mês/Ano" (`03/2027`), "Receitas", "Despesas", "Aportes", "Saldo do Mês", "Saldo Acumulado"; rodapé "Total Anual" em `--cor-total`.
- Tabela categorias: "Categoria", "Total Gasto", "% do Total" (1 casa).
- Gráfico 1: título "Evolução Mensal: Receitas vs. Despesas vs. Aportes ({ano})"; colunas agrupadas (Receitas `--serie-receitas`, Despesas `--serie-despesas`, Aportes `--serie-aportes`), eixo X "Mês/Ano", legenda embaixo, eixo Y e tooltips em R$.
- Gráfico 2: título "Gastos Anuais por Categoria ({ano})"; barras HORIZONTAIS (`indexAxis: 'y'`), uma série `--serie-receitas`, sem legenda, eixo "Categoria".
- Estado vazio (ano sem lançamentos): texto "Nenhum lançamento em {ano}." + link "Cadastrar em Lançamentos"; tabelas/indicadores continuam mostrando zeros.

**Orçamento Mensal** — `h1` "Orçamento Mensal - {ano do mês}"; seletor "Mês Selecionado" (`MesAnoSeletorComponent`, padrão mês atual); texto de apoio "Selecione o mês para atualizar automaticamente o resumo e o orçamento por categoria."
- Indicadores: "Sobra Mês Passado", "Receitas do Mês", "Despesas Realizadas", "Investimentos", "Saldo Final".
- Tabela: "Categoria | Orçamento Definido | Gasto Realizado | Diferença | % Utilizado | Progresso" + linha "Total".
    - "Orçamento Definido" é editável na célula (`input number`, step 0.01, min 0): grava em `change`/Enter com `PUT /orcamento/categorias/{id}`, depois recarrega o mês; em erro, restaura o valor e mostra toast. Linha Total não editável.
    - "Diferença": `>= 0` → badge sucesso; `< 0` → badge perigo.
    - "% Utilizado": `ESTOURADO` → badge perigo; `ATENCAO` → badge alerta; `NORMAL` → texto simples.
    - "Progresso": `BarraProgressoComponent` (largura = `progresso`, cor `--barra-estourada` se `estourado`, senão `--barra-normal`; texto acessível "xx% do orçamento").

**Lançamentos** — `h1` "Lançamentos"; botão primário "Novo lançamento".
- Filtros (linha acima da tabela): Mês/Ano (select "Todos" + meses/ano), Tipo, Categoria, Conta/Carteira, Status, busca por descrição; botão "Limpar filtros".
- Tabela: "ID | Data | Mês/Ano | Tipo | Categoria | Descrição | Conta/Carteira | Valor Previsto | Valor Real | Status | Parcela | Ações" (Editar, Excluir). Badges: Tipo — Receita `sucesso`, Despesa `perigo`, Investimento `info`; Status — "Pago / Recebido" `sucesso`, "Pendente" `alerta`, demais texto simples. "Mês/Ano" com marca "manual" quando `competenciaManual`. Paginação (anterior/próxima + "Página x de y"). Ordenação padrão `data` desc.
- < 640px: cada linha vira um cartão empilhado (CSS com `data-label`), sem rolagem horizontal.
- Formulário (`<dialog>` nativo com `showModal()`), campos na ordem da planilha: Data*, Mês/Ano (mostra a competência sugerida via `GET /lancamentos/competencia-sugerida` ao mudar Data/Conta; link "Informar manualmente" libera um seletor mês/ano; link "Voltar ao automático"), Tipo*, Categoria*, Descrição*, Conta/Carteira*, Valor Previsto, Valor Real, Status (opções + "Sem status"; ao lado de "Recebido" a dica: "Não entra no saldo das contas — só 'Pago / Recebido' entra."), Parcela (texto; placeholder "Única"; ajuda: "Use 1/N (ex.: 1/3) para gerar as parcelas futuras automaticamente. Informe o valor de CADA parcela — ele não é dividido."). Botão salvar desabilitado enquanto envia (evita duplo envio).
- Mensagens (toast): ao salvar com `parcelasGeradas > 0` → título "Parcelamento Concluído", texto "{n} parcela(s) futura(s) criada(s) automaticamente!"; com `aviso` → título "Parcelamento", texto do `aviso`; sem parcelas → "Lançamento salvo."
- Excluir: diálogo "Excluir o lançamento #{id} — {descricao} ({data})? Esta ação não pode ser desfeita. Outras parcelas não serão excluídas." [Cancelar] [Excluir].

**Carteiras e Cartões** — `h1` "Carteiras, Saldos e Faturas de Cartão - {ano}".
- "Painel de Saldos por Conta": "Conta / Carteira | Saldo Inicial | Entradas | Saídas | Saldo Atual" + "Total Geral". "Saldo Inicial" editável na célula (PUT /contas/{id} enviando o `nome` atual). Badge discreto "Cartão" / "Investimentos" nas contas especiais.
- "Acompanhamento Mensal de Faturas - Cartão de Crédito ({ano})" com seletor de ano: "Mês/Ano | Valor Previsto | Fatura Realizada | Status da Fatura" + "Total Anual". Status: Quitada `sucesso`, Em Aberto `alerta`, Sem Lançamentos texto simples.
- "Ciclo do Cartão": `CicloCartaoFormComponent` (Dia de Fechamento, Dia de Vencimento, Dia de Débito Automático, 1–31) — o MESMO componente aparece aqui e em Configurações. Ao salvar, `ConfirmService`: "Alterar o ciclo recalcula o Mês/Ano dos lançamentos do cartão que não têm Mês/Ano manual. Continuar?" e toast "{n} lançamento(s) recalculado(s)."
- Botão "Atualizar status do cartão agora" (ETAPA 6) → toast: título "Débito Automático", texto "{n} lançamento(s) do Cartão de Crédito atualizado(s) para 'Pago / Recebido'." (n = 0 → "Nenhum lançamento para atualizar.").

**Configurações** — `h1` "Configurações e Listas Auxiliares". Seções: "Tipos de Movimentação" (somente leitura), "Status" (somente leitura), "Categorias" (listar, criar, renomear, alternar "Exibir nas tabelas de despesas", excluir com confirmação; erro 409 → "Categoria em uso por lançamentos."), "Contas/Carteiras" (listar, criar, renomear, excluir; contas especiais sem botão excluir), "Ciclo do Cartão". Não há lista de meses (datas são dinâmicas). O orçamento por categoria NÃO é editado aqui (é no Orçamento Mensal).

### 10.4 Componentes compartilhados (contratos)
- `IndicadoresComponent`: `itens = input.required<{rotulo: string; valor: number; formato: 'moeda'|'percentual'; destaque?: boolean}[]>()`.
- `BadgeComponent`: `variante = input<'sucesso'|'alerta'|'perigo'|'info'|'neutro'>('neutro')`, projeta texto. Nunca só cor: sempre texto.
- `BarraProgressoComponent`: `fracao = input.required<number>()`, `estourado = input(false)`, `rotulo = input.required<string>()`; usa `role="progressbar"`, `aria-valuenow`, `aria-label`.
- `MesAnoSeletorComponent`: `model<string>()` em `yyyy-MM` (select de mês + select de ano, ano atual −5 … +10). `AnoSeletorComponent`: `model<number>()` com botões ‹ ›.
- `GraficoComponent`: `config = input.required<ChartConfiguration>()`, `descricao = input.required<string>()`; cria o `Chart` em `afterNextRender`, atualiza em `effect`, destrói via `DestroyRef`; registrar só `BarController, BarElement, CategoryScale, LinearScale, Tooltip, Legend, Title`; `<canvas role="img" [attr.aria-label]="descricao()">`. As configs ficam em `dashboard.charts.ts` como funções puras (`configEvolucao(dto)`, `configCategorias(dto)`).
- `ToastService` (`sucesso/erro/info(titulo?, texto)`, some em 5s; região `aria-live`; erros `role="alert"`), `ConfirmService.confirmar({titulo, texto, rotuloConfirmar}) → Promise<boolean>` (via `<dialog>`).
- `CompetenciaPipe`: `"2027-03"` → `"03/2027"`.

### 10.5 Comportamento transversal
- Estado de página em `signal` (`carregando`/`erro`/`ok` + dados). Zoneless: NUNCA mutar campos simples em callbacks assíncronos; só `signal.set/update`. Componentes são OnPush por padrão no Angular 22. Usar `inject()`, `input()/output()/model()`, `@if/@for` com `track`.
- Erros HTTP: o `erroInterceptor` converte o corpo em `ApiError`; 401 (fora do login) → `AuthService.sair()` + redireciona para `/login` + toast "Sua sessão expirou."; erros de campo (`fieldErrors`) são aplicados aos controles do formulário.
- Formatação: `registerLocaleData(localePt)` + `LOCALE_ID='pt-BR'`; moeda `| currency:'BRL':'symbol':'1.2-2'`; percentual `| percent:'1.1-1'`; datas `| date:'dd/MM/yyyy'`.
- Campos de dinheiro: `<input type="number" inputmode="decimal" step="0.01" min="0">`.
- Acessibilidade: foco visível (outline 2px `--cor-primaria`, offset 2px), tabelas com `<caption class="visually-hidden">` e `scope="col"`, `<dialog>` nativo (Esc fecha, foco preso), contraste ≥ 4,5:1, `prefers-reduced-motion` respeitado, nenhuma informação só por cor.
- Responsivo: ≥ 1024px layout completo; 640–1023px tabelas em contêiner com `overflow-x:auto`; < 640px indicadores em 2 colunas e Lançamentos em cartões. Sem modo escuro na V1.
- Dev: `proxy.conf.json` → `{ "/api": { "target": "http://localhost:8080", "secure": false, "changeOrigin": true } }` referenciado em `angular.json` (`serve.options.proxyConfig`). `API_BASE_URL = '/api'`.

### 10.6 Testes do front (Vitest, mínimo obrigatório)
`CompetenciaPipe`; `authInterceptor` (anexa Bearer só em `/api/` e nunca em login/registro); `authGuard`/`visitanteGuard`; `configEvolucao`/`configCategorias` (3 séries com cores/rótulos; barras horizontais); `BarraProgressoComponent` (largura e cor); `LancamentoFormComponent` (obrigatórios, exibe competência sugerida, mapeia `fieldErrors`).

---

## 11. DADOS DE REFERÊNCIA PARA TESTES (valores EXATOS)

### 11.1 Fixture da planilha (`DadosPlanilhaLoader.carregar(usuarioId)`)
Ciclo 30/6/6. Insere direto pelo repository (NÃO pelo service). Competência = resultado do `CompetenciaCalculator` (deve igualar a coluna Mês/Ano da planilha). Parcela "—" = Única.

| # | Data | Mês/Ano | Tipo | Categoria | Descrição | Conta | Previsto | Real | Status | Parcela |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | 2027-01-05 | 2027-01 | RECEITA | Salário / Renda | Salário Mensal (Exemplo) | Conta Principal | 5500.00 | 5500.00 | PAGO_RECEBIDO | — |
| 2 | 2027-01-05 | 2027-01 | RECEITA | Salário / Renda | Benefício VA/VR (Exemplo) | VA/VR | 900.00 | 900.00 | PAGO_RECEBIDO | — |
| 3 | 2027-01-08 | 2027-01 | DESPESA | Moradia | Aluguel e Condomínio | Conta Principal | 1800.00 | 1800.00 | PAGO_RECEBIDO | — |
| 4 | 2027-01-10 | 2027-01 | DESPESA | Alimentação | Supermercado do Mês | VA/VR | 750.00 | 720.00 | PAGO_RECEBIDO | — |
| 5 | 2027-01-12 | 2027-02 | DESPESA | Transporte | Combustível / Uber | Cartão de Crédito | 400.00 | 380.00 | PAGO_RECEBIDO | — |
| 6 | 2027-01-15 | 2027-02 | DESPESA | Assinaturas | Internet e Streaming | Cartão de Crédito | 220.00 | 220.00 | PAGO_RECEBIDO | — |
| 7 | 2027-01-20 | 2027-01 | INVESTIMENTO | Aportes / Investimentos | Reserva de Emergência (CDB) | Investimentos | 1000.00 | 1000.00 | PAGO_RECEBIDO | — |
| 8 | 2027-02-05 | 2027-02 | RECEITA | Salário / Renda | Salário Mensal (Exemplo) | Conta Principal | 5500.00 | 5500.00 | PAGO_RECEBIDO | — |
| 9 | 2027-02-05 | 2027-02 | DESPESA | Moradia | Aluguel e Condomínio | Conta Principal | 1800.00 | 1800.00 | PENDENTE | — |
| 10 | 2027-02-10 | 2027-03 | DESPESA | Lazer | Restaurante / Cinema | Cartão de Crédito | 350.00 | 0.00 | AGENDADO | 1/2 |
| 11 | 2027-02-12 | 2027-02 | DESPESA | Lazer | Milk Moo | Conta Principal | 0.00 | 22.00 | PAGO_RECEBIDO | — |
| 12 | 2027-02-15 | 2027-03 | DESPESA | Compras | Presente Natal | Cartão de Crédito | 0.00 | 53.30 | AGENDADO | 1/3 |
| 13 | 2027-03-15 | 2027-04 | DESPESA | Compras | Presente Natal | Cartão de Crédito | 0.00 | 53.30 | AGENDADO | 2/3 |
| 14 | 2027-04-15 | 2027-05 | DESPESA | Compras | Presente Natal | Cartão de Crédito | 0.00 | 53.30 | AGENDADO | 3/3 |

Orçamentos (`orcamento_mensal`): Moradia 1800.00; Alimentação 900.00; Transporte 500.00; Saúde 300.00; Educação 250.00; Lazer 400.00; Assinaturas 250.00; Compras 350.00; Impostos / Taxas 150.00; Outros Gastos 200.00 (total 5100.00). Saldos iniciais: todos 0.00.
(O lançamento #10 "1/2" não tem "2/2" na planilha original — manter assim.)

### 11.2 Tabelas de teste (ID → asserções)
Comparar `BigDecimal` com `isEqualByComparingTo`.

**AUTH-1** registro → 201, token, 12 categorias (10 com `exibirEmDespesas=true`; `orcamentoMensal` 0; ordem 1..12), 5 contas (saldo 0; Cartão=`CARTAO_CREDITO`, Investimentos=`INVESTIMENTOS`, demais null), ciclo 30/6/6. **AUTH-2** e-mail duplicado (mesmo com caixa diferente) → 409. **AUTH-3** login ok → 200; senha errada e e-mail inexistente → 401 com a MESMA mensagem. **AUTH-4** `/auth/me` sem token → 401; com token → 200. **AUTH-5** token adulterado, expirado, assinado com outra chave ou sem `iss` → 401. **AUTH-6** senha < 8 → 400 com `fieldErrors`; corpo com campo desconhecido (`usuarioId`) → 400. **AUTH-7** `senha_hash` começa com `$2` e a senha nunca aparece em resposta.

**ISO-1** usuário B: GET/PUT/DELETE no id de lançamento do A → 404. **ISO-2** listagem de B nunca contém dados de A; mesmo nome de categoria é permitido em usuários diferentes. **ISO-3** criar lançamento do B com `categoriaId`/`contaId` do A → 422; salvar direto no repository viola a FK composta (`DataIntegrityViolationException`). **ISO-4** com a planilha carregada para A, Dashboard/Orçamento/Carteiras/Faturas de B retornam tudo zerado.

**CFG-1** listas e ordem após registro. **CFG-2** criar/renomear categoria e conta; nome duplicado (sem diferenciar caixa) → 409; `ordem = max+1`. **CFG-3** conta especial: renomear e alterar saldo OK; excluir → 422. **CFG-4** `GET /configuracoes`: `tipos` = Receita, Despesa, Investimento; `status` = Pago / Recebido, Pendente, Agendado, Recebido (nessa ordem). **CFG-5** `orcamentoMensal` não muda por `PUT /categorias`. **CFG-6** excluir categoria/conta com lançamento → 409; sem lançamento → 204.

**COMP** (ciclo fechamento/vencimento → competência esperada):
| ID | Data | Conta | Ciclo | Esperado |
|---|---|---|---|---|
| COMP-1 | 2027-01-05 | Conta Principal | 30/6 | 2027-01 |
| COMP-2 | 2027-01-12 | Cartão | 30/6 | 2027-02 |
| COMP-3 | 2027-01-30 | Cartão | 30/6 | 2027-02 |
| COMP-4 | 2027-01-31 | Cartão | 30/6 | 2027-03 |
| COMP-5 | 2027-12-15 | Cartão | 30/6 | 2028-01 |
| COMP-6 | 2027-12-31 | Cartão | 30/6 | 2028-02 |
| COMP-7 | 2027-03-03 | Cartão | 5/12 | 2027-03 |
| COMP-8 | 2027-03-06 | Cartão | 5/12 | 2027-04 |
| COMP-9 | 2027-03-10 | Cartão | 25/6 | 2027-04 |
| COMP-10 | as 14 linhas da 11.1 | — | 30/6 | coluna "Mês/Ano" idêntica à planilha |

**LANC-1** CRUD feliz (POST 201 → GET → PUT → DELETE 204 → GET 404). **LANC-2** validações: valor negativo, descrição vazia, data fora de 2000–2100, campo desconhecido → 400; parcela inválida → 422. **LANC-3** categoria/conta de outro usuário → 422. **LANC-4** filtros (competência, tipo, categoria, conta, status, `q` sem diferenciar caixa), combinações, `sort` fora da lista → 400, paginação (`size=2` com 14 linhas → `totalPaginas=7`). **LANC-5** competência automática (conta comum 2027-01-05 → 2027-01; cartão 2027-01-12 → 2027-02; `competenciaManual=false`). **LANC-6** manual: `competencia="2027-06"` → `competenciaManual=true` e não muda ao alterar a data; PUT com `competencia=null` volta ao automático. **LANC-7** PUT que muda Data/Conta recalcula (não manual). **LANC-8** `competencia-sugerida?data=2027-01-31&contaId=<cartão>` → `2027-03`. **LANC-9** `PUT /cartao/config {diaFechamento:10, diaVencimento:6, diaDebitoAutomatico:6}` com a fixture: `lancamentosRecalculados = 5`; competências novas do cartão: #5→2027-03, #6→2027-03, #10→2027-03 (inalterado), #12→2027-04, #13→2027-05, #14→2027-06; lançamentos de conta comum e os de competência manual (marcar um como manual=2027-09 antes) ficam intocados. **LANC-10** ordenação padrão `data desc, id desc`.

**PARC**
- PARC-1: POST Presente Natal (cartão, 2027-02-15, previsto 0.00, real 53.30, AGENDADO, parcela `1/3`) → 3 lançamentos com datas 2027-02-15, 2027-03-15, 2027-04-15; competências 2027-03, 2027-04, 2027-05; parcelas `1/3`, `2/3`, `3/3`; as duas geradas `AGENDADO`; valores iguais ao informado (53.30, sem dividir); `parcelasGeradas=2`.
- PARC-2: 2027-01-31 conta comum `1/4` → datas 2027-01-31, 2027-02-28, 2027-03-31, 2027-04-30; 2028-01-31 `1/2` → 2028-02-29.
- PARC-3: 2027-01-31 cartão (30/6) `1/3` → competências 2027-03, 2027-03, 2027-05.
- PARC-4: `1/120` → 120 linhas; `1/121`, `1/1`, `abc`, `0/3`, `4/3` → 422; `2/3` digitado manualmente → grava 1 linha e NÃO gera.
- PARC-5: repetir o POST do PARC-1 idêntico → grava só a linha `1/3` (total 4 linhas), `parcelasGeradas=0`, `aviso="As parcelas futuras deste lançamento já existem."`.
- PARC-6: `@MockitoSpyBean LancamentoRepository` lançando exceção no `saveAll` das parcelas → resposta 500 e NENHUMA linha gravada (nem a 1/N).
- PARC-7: PUT mudando `parcela` de "Única" para `1/3` gera parcelas; PUT mantendo `1/3` e mudando só a descrição NÃO gera.
- PARC-8: 1ª parcela com `competencia="2027-06"` → parcelas 2027-06, 2027-07, 2027-08, todas `competenciaManual=true`.
- PARC-9: duas criações simultâneas e idênticas (2 threads) → exatamente uma linha `2/3` e uma `3/3`.

**DEB** (fixture, ciclo 30/6/6; `executarParaUsuario(uid, hoje)`, partindo SEMPRE do estado inicial, exceto onde dito):
- DEB-1: hoje 2027-03-05 → 0. DEB-2: hoje 2027-03-06 → 2 (ids #10 e #12, competência 2027-03) e ambos `PAGO_RECEBIDO`. DEB-3: repetir no mesmo dia → 0 (idempotente).
- DEB-4: hoje 2027-04-06 → 3 (#10, #12, #13). DEB-5: hoje 2027-05-06 → 4 (#10, #12, #13, #14).
- DEB-6: nunca altera conta que não seja cartão (o aluguel #9 continua `PENDENTE`), status nulo, nem lançamentos de outro usuário.
- DEB-7: débito no dia 31 com lançamento de cartão `AGENDADO` de competência 2027-02: hoje 2027-02-27 → 0; hoje 2027-02-28 → 1. Em 2028 (bissexto), competência 2028-02: hoje 2028-02-28 → 0; hoje 2028-02-29 → 1.
- DEB-8 (fuso): `Clock` fixo em `2027-03-07T01:00:00Z` (= 2027-03-06 22:00 em São Paulo) → o agendador usa o dia 2027-03-06 e atualiza 2.
- DEB-9: `POST /cartao/debito-automatico/executar` retorna `{atualizados:n}` só do usuário logado.
- DEB-10: lançamento de cartão do tipo RECEITA com status `PENDENTE` ou `RECEBIDO` também vira `PAGO_RECEBIDO` (sem filtro de tipo).

**CART-1** saldos com a fixture:
| Conta | Saldo inicial | Entradas | Saídas | Saldo atual |
|---|---|---|---|---|
| Conta Principal | 0.00 | 11000.00 | 1822.00 | 9178.00 |
| VA/VR | 0.00 | 900.00 | 720.00 | 180.00 |
| Cartão de Crédito | 0.00 | 0.00 | 600.00 | -600.00 |
| Investimentos | 0.00 | 1000.00 | 0.00 | 1000.00 |
| Dinheiro / Reserva | 0.00 | 0.00 | 0.00 | 0.00 |
| **Total Geral** | 0.00 | 12900.00 | 3142.00 | 9758.00 |
(O aluguel pendente #9 NÃO entra nas saídas.)
**CART-2** variantes: saldo inicial 500.00 em Dinheiro / Reserva → saldo atual 500.00; receita 100.00 com status `RECEBIDO` na Conta Principal NÃO altera entradas; investimento 200.00 `PAGO_RECEBIDO` na Conta Principal NÃO altera entradas nem saídas dessa conta; despesa `PENDENTE` não altera saídas.

**FAT-1** faturas 2027 com a fixture:
| Mês | Previsto | Realizada | Status |
|---|---|---|---|
| 2027-01 | 0.00 | 0.00 | SEM_LANCAMENTOS |
| 2027-02 | 620.00 | 600.00 | QUITADA |
| 2027-03 | 350.00 | 53.30 | EM_ABERTO |
| 2027-04 | 0.00 | 53.30 | EM_ABERTO |
| 2027-05 | 0.00 | 53.30 | EM_ABERTO |
| 2027-06 a 2027-12 | 0.00 | 0.00 | SEM_LANCAMENTOS |
| **Total** | 970.00 | 759.90 | — |
**FAT-2** variantes: receita PENDENTE no cartão num mês com despesa quitada → EM_ABERTO; mês só com lançamento de valores 0.00 e status PENDENTE → SEM_LANCAMENTOS; despesa de cartão com status `RECEBIDO` ou sem status → QUITADA; competência de outro ano não entra.

**ORC** (orçamentos da 11.1):
- ORC-1 (mês 2027-03, o selecionado na planilha): resumo = sobra 5904.70, receitas 0.00, despesas 53.30, investimentos 0.00, saldoFinal 5851.40. Linha Compras: orçamento 350.00, gasto 53.30, diferença 296.70, percentual 0.152286, NORMAL, estourado false; demais categorias: gasto 0.00, diferença = orçamento, percentual 0.000000. Total: 5100.00 / 53.30 / 5046.70 / 0.010451 / NORMAL.
- ORC-2 (mês 2027-02): sobra 2280.00, receitas 5500.00, despesas 2422.00, investimentos 0.00, **saldoFinal 5358.00** (comportamento da planilha; por competência seria 5958.00 — NÃO corrigir; ver 8.8 item 1).
- ORC-3 (mês 2027-01): sobra 0.00, receitas 6400.00, despesas 2520.00, investimentos 1000.00, saldoFinal 2880.00. Moradia 1800/1800 → percentual 1.000000 → ATENCAO (100% exato NÃO é ESTOURADO); Alimentação 720/900 → 0.800000 → ATENCAO. Total 2520.00 → 0.494118 NORMAL.
- ORC-4 (mês 2027-02, sinalização): Moradia 1.000000 ATENCAO; Transporte 380/500 = 0.760000 NORMAL; Lazer 22/400 = 0.055000 NORMAL; Assinaturas 220/250 = 0.880000 ATENCAO; Total 2422.00 → 0.474902 NORMAL.
- ORC-5 (sintético): orçamento 100.00 e gasto 100.01 → percentual 1.000100, ESTOURADO, progresso 1.000000, estourado true; orçamento 0.00 e gasto 10.00 → percentual 0.000000, NORMAL, progresso 1.000000, estourado true; orçamento 0.00 e gasto 0.00 → tudo 0 e false.
- ORC-6: `PUT /orcamento/categorias/{id}` persiste (o GET seguinte reflete); valor negativo → 400; categoria de outro usuário → 404.
- ORC-7 (mês 2027-06): sobra 5798.10, receitas/despesas/investimentos 0.00, saldoFinal 5798.10.

**DASH** (ano 2027, fixture):
- DASH-1 indicadores: rendaTotal 11900.00; gastosTotais 5101.90; totalInvestido 1000.00; taxaPoupanca 0.571269; saldoLiquido 5798.10.
- DASH-2 evolução (12 linhas) e totais:
  | Mês | Receitas | Despesas | Aportes | Saldo do Mês | Saldo Acumulado |
  |---|---|---|---|---|---|
  | 2027-01 | 6400.00 | 2520.00 | 1000.00 | 2880.00 | 2880.00 |
  | 2027-02 | 5500.00 | 2422.00 | 0.00 | 3078.00 | 5958.00 |
  | 2027-03 | 0.00 | 53.30 | 0.00 | -53.30 | 5904.70 |
  | 2027-04 | 0.00 | 53.30 | 0.00 | -53.30 | 5851.40 |
  | 2027-05 | 0.00 | 53.30 | 0.00 | -53.30 | 5798.10 |
  | 2027-06 a 2027-12 | 0.00 | 0.00 | 0.00 | 0.00 | 5798.10 |
  | **Total Anual** | 11900.00 | 5101.90 | 1000.00 | 5798.10 | 5798.10 |
- DASH-3 categorias (ordem da tabela): Moradia 3600.00 → 0.705619; Alimentação 720.00 → 0.141124; Transporte 380.00 → 0.074482; Saúde 0.00 → 0.000000; Educação 0.00 → 0.000000; Lazer 22.00 → 0.004312; Assinaturas 220.00 → 0.043121; Compras 159.90 → 0.031341; Impostos / Taxas 0.00 → 0.000000; Outros Gastos 0.00 → 0.000000.
- DASH-4: ano 2026 (sem dados) → tudo 0.00, taxa 0.000000, 12 linhas zeradas, sem erro.
- DASH-5: despesa de 100.00 em "Salário / Renda" (competência 2027-06) soma em gastosTotais (5201.90) e na evolução (jun = 100.00), mas `despesasPorCategoria` mantém os mesmos valores e percentuais.
- DASH-6: lançamento de cartão com Data 2027-12-31 (competência 2028-02) NÃO entra no Dashboard 2027 e aparece no de 2028.

---

## 12. ETAPAS (executar uma por vez)

Regra comum: testes primeiro; `mvnw test` e `npm test -- --watch=false && npm run build` verdes; reportar (seção 0, item 5) e PARAR.

### ETAPA 0 — Preparação do repositório (sem código de domínio)
1. `.gitignore` (6.4). `pom.xml`: só jjwt 0.13.0 (6.1). Substituir `application.properties` e `application-teste.properties` (6.2, 6.3).
2. Criar `config/AppProperties`, `config/ClockConfig`; adicionar `@ConfigurationPropertiesScan` à classe principal.
3. `FinancialPortfolioApplicationTests`: adicionar `@ActiveProfiles("teste")`.
4. Criar `.github/copilot-instructions.md` com o texto da seção 1 (sem o título) e um `README.md` curto (pré-requisitos, variáveis de ambiente, como rodar back/front/testes, perfis `teste` e `demo`).
5. Conferir que esta especificação está em `docs/ESPECIFICACAO.md` (se não, avisar o usuário).
   Aceite: `mvnw test` verde; subir o perfil padrão SEM `JWT_SECRET` falha com mensagem clara de placeholder não resolvido; `mvnw spring-boot:run -Dspring-boot.run.profiles=teste` sobe (Flyway sem migrations é aceitável nesta etapa).

### ETAPA 1 — Modelo base, segurança e autenticação (back + front base)
Back:
1. Migrations V1 e V2 (7.1); enums, entidades `Usuario`, `ConfiguracaoCartao`, `Categoria`, `Conta` e repositories.
2. `security/*`, `AuthService`, `UsuarioOnboardingService` (7.3), `AuthController`, `GlobalExceptionHandler` + exceções (9.3), `OpenApiConfig` (esquema bearer), `UsuarioAtual`.
3. Testes: AUTH-1..7; `JwtServiceTest` (gera/valida; rejeita adulterado, expirado, outra chave, sem `iss`); contexto sobe com `ddl-auto=validate`.
   Front:
4. Criar o projeto (na raiz do repo; comando validado com CLI 22.3.2):
```bash
npx --yes @angular/cli@22.3.2 new carteira-web --directory frontend --style=css --routing --ssr=false --skip-git --package-manager=npm --ai-config=none --defaults
cd frontend && npm install chart.js@4.6.3 @fontsource/roboto@5.3.1
```
5. `proxy.conf.json` + `angular.json` (10.5); `index.html` (`lang="pt-BR"`, título "Carteira Web"); `styles.css` com tokens e fontes (10.1); apagar o `app.html` de exemplo.
6. `core/*` (locale, `API_BASE_URL`, auth service/interceptors/guards, `ErroInterceptor`, toast, confirm), shell e rotas (10.2) com `EmConstrucaoComponent`, telas Login e Registro; trocar o `app.spec.ts` gerado por testes reais.
7. Testes front: `authInterceptor`, `authGuard`, `visitanteGuard`, `ToastService`.
   Aceite: Swagger/curl: registrar → token → `/api/auth/me`; navegador: registrar, sair, entrar; F5 mantém a sessão; token inválido/expirado volta ao login com aviso.

### ETAPA 2 — Configurações: categorias e contas (módulo 5, parte 1)
Back: `ConfiguracoesService/Controller`, `CategoriaService/Controller`, `ContaService/Controller`, DTOs. Regras: nome único por usuário sem diferenciar caixa (409); `ordem = max+1`; conta com `funcao` pode renomear/alterar saldo, mas não excluir (422); exclusão em uso → 409 (teste completo em CFG-6, Etapa 3); `orcamentoMensal` só muda pelo endpoint de orçamento (Etapa 7).
Testes: CFG-1..5, ISO-2 (parcial).
Front: `ConfiguracoesService` (cache em signal), `ConfiguracoesPage` com "Tipos de Movimentação", "Status", "Categorias", "Contas/Carteiras" (10.3); trocar a rota `/configuracoes`.
Aceite: criar/renomear/excluir categoria e conta pela tela; não excluir conta especial; mensagens em pt-BR.

### ETAPA 3 — Lançamentos (módulo 3) e ciclo do cartão
Back:
1. `V3__lancamentos.sql`; entidade `Lancamento`; `LancamentoRepository` (`JpaSpecificationExecutor`, `@EntityGraph(attributePaths={"categoria","conta"})` em `findAll(Specification, Pageable)`) e `LancamentoSpecs` (sempre filtra `usuarioId`).
2. `CompetenciaCalculator` (8.2); `LancamentoService` (criar/atualizar/excluir/buscar/listar/sugerirCompetencia/recalcularCompetenciasDoCartao); `LancamentoController`; `ConfiguracaoCartaoService` + `CartaoController` (GET/PUT `/cartao/config` com recálculo).
3. Nesta etapa a coluna `parcela` é apenas gravada (a geração é a Etapa 4).
4. `CategoriaService.excluir` e `ContaService.excluir` passam a responder 409 quando em uso.
5. `demo/DadosPlanilhaLoader` (11.1) e `DemoDataRunner` (`@Profile("demo")`, usuário `app.demo.email`/`app.demo.senha`; `application-demo.properties` com `app.demo.email=demo@carteira.local` e `app.demo.senha=${DEMO_SENHA}` — sem senha default; idempotente).
   Testes: COMP-1..10, LANC-1..10, CFG-6, ISO-1..3.
   Front: `LancamentosPage` + `LancamentoFormComponent` (10.3), `CicloCartaoFormComponent` em Configurações, `CompetenciaPipe`, `BadgeComponent`; trocar a rota `/lancamentos`.
   Aceite: com o perfil `demo`, a tela Lançamentos mostra as 14 linhas com a coluna Mês/Ano igual à planilha; criar cartão em 2027-01-31 sugere `03/2027`.

### ETAPA 4 — Parcelamento automático
Back: `ParcelamentoService` (8.3), `UsuarioRepository.travarPorId`, integração em `LancamentoService.criar/atualizar`, `existsBy...` no repository.
Testes: PARC-1..9.
Front: texto de ajuda e toasts do formulário (10.3); recarregar a lista após salvar.
Aceite: criar "Presente Natal 1/3" gera as 3 linhas da planilha (datas e competências do PARC-1).

### ETAPA 5 — Carteiras e Cartões (saldos + faturas)
Back: `CarteiraService`, `FaturaService`, `CarteiraController` (8.7).
Testes: CART-1, CART-2, FAT-1, FAT-2, ISO-4 (parcial).
Front: `CarteirasPage` (painel de saldos com Saldo Inicial editável; faturas com seletor de ano; `CicloCartaoFormComponent`); trocar a rota `/carteiras`.
Aceite: com `demo`, os valores batem com as tabelas CART-1 e FAT-1.

### ETAPA 6 — Automação do débito automático
Back: `DebitoAutomaticoService`, `LancamentoRepository.marcarCartaoComoPago`, `DebitoAutomaticoScheduler`, `SchedulingConfig`, endpoint manual (8.4).
Testes: DEB-1..10 (DEB-8 usa `RelogioDeTeste`).
Front: botão "Atualizar status do cartão agora" em Carteiras e Cartões + toast (10.3).
Aceite: o agendador sobe no perfil padrão (e não no `teste`); a execução manual funciona.

### ETAPA 7 — Orçamento mensal
Back: `OrcamentoService`, `OrcamentoController` (8.6). Testes: ORC-1..7.
Front: `OrcamentoPage` com `MesAnoSeletorComponent`, `IndicadoresComponent`, `BarraProgressoComponent`, edição inline do orçamento; trocar a rota `/orcamento`.
Aceite: com `demo`, o mês 03/2027 mostra os valores da planilha (sobra 5.904,70; saldo final 5.851,40; total orçado 5.100,00; % total 1,0%).

### ETAPA 8 — Dashboard anual
Back: `DashboardService`, `DashboardController` (8.5). Testes: DASH-1..6, ISO-4.
Front: `DashboardPage`, `dashboard.charts.ts`, `GraficoComponent`, `AnoSeletorComponent`; trocar a rota `/dashboard`.
Aceite: com `demo`, o Dashboard 2027 mostra os valores de DASH-1..3 e os dois gráficos acompanham o ano selecionado.

### ETAPA 9 — Validação final e acabamento
1. Suíte completa back e front verdes. Subir em PostgreSQL real com o perfil `demo` e conferir, tela a tela, os valores da seção 11 (checklist no relatório).
2. Remover `EmConstrucaoComponent`. Completar o `README.md`. Criar `docs/INCONSISTENCIAS.md` a partir da tabela 8.8.
3. Revisão de segurança: nenhum segredo no repositório; só 2 rotas públicas; campos desconhecidos → 400; recurso alheio → 404; CORS restrito.
4. Verificar os 12 critérios de conclusão da V1: (1) 5 módulos; (2) CRUD de lançamentos; (3) indicadores = fórmulas; (4) orçamentos; (5) saldos; (6) faturas; (7) débito automático; (8) parcelas; (9) gráficos com dados do banco; (10) autenticação + isolamento; (11) testes passando; (12) sem dependência da planilha.

---

## 13. RESTRIÇÕES, ACEITE E PONTOS DE REVISÃO

Restrições (não fazer):
- Não quebrar o que já existe (seção 2 "PRESERVAR"). Não editar migration commitada. Não trocar a stack. Não migrar para Spring Boot 4.
- Não inventar campos, telas, endpoints ou regras fora desta spec. Não copiar o domínio de outros projetos (metas, transações recorrentes etc. não existem na planilha).
- Não calcular indicadores no frontend. Não aceitar `usuarioId` do cliente. Não usar `double`/`float` para dinheiro.
- Não "corrigir" os comportamentos da seção 8.8.

Aceite global: cada ID da seção 11 tem um teste automatizado verde; os valores exibidos nas telas (perfil `demo`) coincidem com a planilha; todas as regras de 8.8 estão cobertas por teste.

Pontos de revisão (onde os bugs costumam nascer — verifique antes de reportar):
1. Virada de ano na competência (dezembro → janeiro) e cartão com dia 31.
2. `plusMonths` sempre a partir da data ORIGINAL da parcela (31/01 → 28/02 → 31/03).
3. `BigDecimal`: escala 2/6, `HALF_UP`, divisão por zero, soma vazia = 0.00 (nunca `null`).
4. Status "Recebido" fora dos saldos; "Pago / Recebido" é o único que conta.
5. Consultas sem filtro de `usuarioId`; id de outro usuário devolvendo 403/200 em vez de 404.
6. "Hoje" calculado em UTC em vez de `America/Sao_Paulo`.
7. Ano sem dados: zeros em vez de `null`/`NaN`; Dashboard sempre com 12 linhas.
8. Excluir categoria/conta em uso respondendo 500 em vez de 409.
9. Atualização em massa do débito automático: não alterar status nulo nem contas que não sejam cartão.
10. Zoneless: estado mutado fora de `signal` (a tela não atualiza).