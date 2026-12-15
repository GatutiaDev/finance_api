CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(120) NOT NULL,
    email         VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE accounts (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    type            VARCHAR(20) NOT NULL,
    initial_balance NUMERIC(19,2) NOT NULL DEFAULT 0,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE categories (
    id      BIGSERIAL PRIMARY KEY,
    name    VARCHAR(80) NOT NULL,
    type    VARCHAR(20) NOT NULL,
    -- user_id nulo = categoria padrao do sistema, compartilhada entre usuarios
    user_id BIGINT NULL REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE transactions (
    id                BIGSERIAL PRIMARY KEY,
    description       VARCHAR(200) NOT NULL,
    amount            NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    type              VARCHAR(20) NOT NULL,
    transaction_date  DATE NOT NULL,
    account_id        BIGINT NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    category_id       BIGINT NOT NULL REFERENCES categories(id),
    user_id           BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at        TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_transaction_account ON transactions(account_id);
CREATE INDEX idx_transaction_date ON transactions(transaction_date);
CREATE INDEX idx_account_user ON accounts(user_id);
CREATE INDEX idx_category_user ON categories(user_id);

-- Categorias padrao do sistema (disponiveis para todos os usuarios)
INSERT INTO categories (name, type, user_id) VALUES
    ('Salário', 'INCOME', NULL),
    ('Freelance', 'INCOME', NULL),
    ('Alimentação', 'EXPENSE', NULL),
    ('Transporte', 'EXPENSE', NULL),
    ('Moradia', 'EXPENSE', NULL),
    ('Lazer', 'EXPENSE', NULL),
    ('Saúde', 'EXPENSE', NULL);
