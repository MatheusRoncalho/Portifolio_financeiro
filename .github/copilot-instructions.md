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
