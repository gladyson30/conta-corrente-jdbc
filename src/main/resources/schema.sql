CREATE TABLE conta (
    id      BIGSERIAL PRIMARY KEY,
    numero  VARCHAR(20)    NOT NULL UNIQUE,
    titular VARCHAR(100)   NOT NULL,
    saldo   NUMERIC(15, 2) NOT NULL DEFAULT 0
);

CREATE TABLE movimentacao (
    id               BIGSERIAL PRIMARY KEY,
    conta_id         BIGINT         NOT NULL REFERENCES conta (id),
    tipo             VARCHAR(30)    NOT NULL,
    valor            NUMERIC(15, 2) NOT NULL,
    data_hora        TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    conta_destino_id BIGINT         REFERENCES conta (id)
);

CREATE INDEX idx_movimentacao_conta ON movimentacao (conta_id);