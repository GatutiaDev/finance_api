# finance-api

API REST de controle de gastos pessoais, construída com Spring Boot. Projeto pensado como peça de portfólio: CRUD completo, relacionamentos entre entidades, autenticação, validações, paginação e filtros.

## Stack

- Java 21 + Spring Boot 3.3
- Spring Data JPA + PostgreSQL (H2 em testes)
- Spring Security + JWT (esqueleto pronto para implementação)
- Flyway para versionamento do schema
- Bean Validation
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, Testcontainers

## Diagrama de entidades

```mermaid
erDiagram
    USER ||--o{ ACCOUNT : possui
    USER ||--o{ CATEGORY : cria
    USER ||--o{ TRANSACTION : registra
    ACCOUNT ||--o{ TRANSACTION : origina
    CATEGORY ||--o{ TRANSACTION : classifica

    USER {
        bigint id PK
        varchar name
        varchar email UK
        varchar password_hash
        timestamp created_at
    }

    ACCOUNT {
        bigint id PK
        varchar name
        varchar type "CHECKING, SAVINGS, WALLET, CREDIT_CARD"
        numeric initial_balance
        bigint user_id FK
        timestamp created_at
    }

    CATEGORY {
        bigint id PK
        varchar name
        varchar type "INCOME ou EXPENSE"
        bigint user_id FK "nulo = categoria padrao do sistema"
    }

    TRANSACTION {
        bigint id PK
        varchar description
        numeric amount
        varchar type "INCOME ou EXPENSE"
        date transaction_date
        bigint account_id FK
        bigint category_id FK
        bigint user_id FK
        timestamp created_at
    }
```

**Relacionamentos:**

- Um `User` possui várias `Account` (1:N) e várias `Category` próprias (1:N) — além de poder usar categorias padrão do sistema (`user_id` nulo).
- Uma `Transaction` sempre pertence a um `Account` e a uma `Category` (N:1 cada), e é sempre vinculada diretamente ao `User` dono (para simplificar checagens de autorização sem precisar navegar por `Account`).
- `amount` é sempre positivo; o sinal da movimentação é dado pelo campo `type` (INCOME/EXPENSE).

## Estrutura do projeto

```
finance-api/
├── pom.xml
├── src/main/java/com/portfolio/finance/
│   ├── FinanceApiApplication.java
│   ├── config/           # SecurityConfig, OpenApiConfig, etc.
│   ├── controller/       # Endpoints REST (a implementar)
│   ├── dto/
│   │   ├── request/      # Payloads de entrada
│   │   └── response/     # Payloads de saída
│   ├── entity/           # User, Account, Category, Transaction
│   ├── enums/            # AccountType, TransactionType
│   ├── exception/        # ApiError, GlobalExceptionHandler
│   ├── mapper/           # Entity <-> DTO (MapStruct sugerido)
│   ├── repository/       # Spring Data JPA repositories
│   ├── security/         # JwtAuthenticationFilter, JwtService
│   └── service/          # Regras de negócio (a implementar)
└── src/main/resources/
    ├── application.properties
    ├── application-test.properties
    └── db/migration/
        └── V1__init.sql
```

## Como rodar

Pré-requisitos: Java 21, Maven, um PostgreSQL local (ou via Docker).

```bash
# subir um Postgres rápido para desenvolvimento
docker run --name finance-db -e POSTGRES_DB=finance_db \
  -e POSTGRES_USER=finance -e POSTGRES_PASSWORD=finance \
  -p 5432:5432 -d postgres:16

# rodar a aplicação (Flyway aplica as migrations automaticamente)
mvn spring-boot:run
```

> O projeto não inclui o Maven Wrapper (`mvnw`). Se preferir usá-lo, gere com
> `mvn -N wrapper:wrapper` na raiz do projeto (requer Maven instalado localmente
> só nesse primeiro passo).

A API sobe em `http://localhost:8080`. Documentação interativa em `http://localhost:8080/swagger-ui.html`.

Para rodar os testes (usa H2 em memória via o profile `test`):

```bash
mvn test
```

## O que já está pronto neste esqueleto

- Estrutura de pacotes em camadas (controller / service / repository / entity).
- 4 entidades JPA mapeadas com relacionamentos, validações Bean Validation e índices.
- Migration Flyway (`V1__init.sql`) com o schema completo + categorias padrão pré-cadastradas.
- `SecurityConfig` stateless, `PasswordEncoder` (BCrypt) e um filtro JWT esqueleto (`JwtAuthenticationFilter`) pronto para receber a implementação de geração/validação de token.
- Tratamento de erro centralizado (`GlobalExceptionHandler`) retornando um payload de erro consistente.
- Repositórios Spring Data para as 4 entidades, incluindo `JpaSpecificationExecutor` em `TransactionRepository` para suportar filtros dinâmicos.

## Próximos passos sugeridos

1. Implementar `JwtService` (geração/validação do token) e completar o `JwtAuthenticationFilter`.
2. Criar os DTOs de request/response e os `Controller`/`Service` de `Account`, `Category` e `Transaction` (CRUD + paginação/filtros via `Specification`).
3. Endpoint de registro/login em `AuthController`.
4. Endpoint agregado `/api/reports/summary` (saldo, total por categoria no período).
5. Testes de integração com Testcontainers para os repositórios e testes unitários de serviço com Mockito.
6. `Dockerfile` + `docker-compose.yml` para subir aplicação + banco com um comando só.
