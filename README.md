# Carteira Web

Aplicação Web para reproduzir a planilha financeira e o script existentes.

## Pré-requisitos

- JDK 21
- PostgreSQL em `localhost:5432`, banco `db_financial_portfolio`
- Node.js 22.22.3 ou superior e npm 10 ou superior

## Variáveis de ambiente

- `DB_PASSWORD`: senha do PostgreSQL
- `JWT_SECRET`: segredo base64 de pelo menos 32 bytes
- Opcionais: `DB_URL`, `DB_USER`, `JWT_EXPIRATION_MS`, `CORS_ALLOWED_ORIGINS`

Exemplo para gerar o segredo:

```bash
openssl rand -base64 48
```

## Executar

Backend:

```bash
mvnw.cmd spring-boot:run
```

Frontend:

```bash
cd frontend
npm install
npm start
```

## Testes

Backend:

```bash
mvnw.cmd test
```

Frontend:

```bash
cd frontend
npm test -- --watch=false
npm run build
```

## Perfis

- `teste`: H2 em memória para testes
- `demo`: dados demonstrativos da planilha
