-- 1) Crie o banco (uma vez só), conectado como postgres:
--      CREATE DATABASE agenda;
-- 2) Conecte-se ao banco "agenda" e execute o restante deste arquivo.

CREATE TABLE IF NOT EXISTS agenda (
    id        SERIAL PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL,
    email     VARCHAR(100),
    telefone1 VARCHAR(20),
    telefone2 VARCHAR(20)
);

-- Se a tabela "contato" já existia (do projeto antigo) e NÃO tem a coluna id,
-- o comando acima não a altera. Escolha UMA das opções:
--   a) apagar e recriar (perde os dados):   DROP TABLE contato;  e rode o CREATE de novo
--   b) manter os dados:                     ALTER TABLE contato ADD COLUMN id SERIAL PRIMARY KEY;
