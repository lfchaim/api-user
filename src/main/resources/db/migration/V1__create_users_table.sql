-- Migration V1: criacao da tabela de usuarios
-- Habilita a extensao para geracao de UUID (opcional, UUID e gerado pela aplicacao)
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS users (
    uuid         UUID         NOT NULL,
    login        VARCHAR(50)  NOT NULL,
    email        VARCHAR(100) NOT NULL,
    senha_cripto VARCHAR(255) NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (uuid),
    CONSTRAINT uk_users_login UNIQUE (login),
    CONSTRAINT uk_users_email UNIQUE (email)
);

-- Indices auxiliares para buscas por login e email
CREATE INDEX IF NOT EXISTS idx_users_login ON users (login);
CREATE INDEX IF NOT EXISTS idx_users_email ON users (email);
