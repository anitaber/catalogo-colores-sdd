-- Esquema del catálogo (data-model §5; research R-06, R-07, R-09).
-- Collation utf8mb4_0900_ai_ci: compara sin mayúsculas ni tildes (D14).

CREATE TABLE color_group (
    code           VARCHAR(20)  NOT NULL,
    name           VARCHAR(50)  NOT NULL,
    value_required BOOLEAN      NOT NULL,
    parent_rule    VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_color_group PRIMARY KEY (code)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- Número de la solicitud sin AUTO_INCREMENT: lo asigna sequence_counter, sin huecos (D18).
CREATE TABLE color_request (
    id           BIGINT       NOT NULL,
    action_type  VARCHAR(20)  NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    creator_id   VARCHAR(100) NOT NULL,
    name         VARCHAR(150) NOT NULL,
    group_code   VARCHAR(20)  NOT NULL,
    value        VARCHAR(80)  NULL,
    parent_code  VARCHAR(20)  NULL,
    created_at   DATETIME(6)  NOT NULL,
    verified_at  DATETIME(6)  NULL,
    decided_at   DATETIME(6)  NULL,
    approver_id  VARCHAR(100) NULL,
    color_code   VARCHAR(20)  NULL,
    CONSTRAINT pk_color_request PRIMARY KEY (id),
    CONSTRAINT fk_color_request_group FOREIGN KEY (group_code) REFERENCES color_group (code)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE INDEX ix_color_request_status ON color_request (status);
CREATE INDEX ix_color_request_creator ON color_request (creator_id);

-- name: tal como la escribe el Creador (D21); name_key: normalizada sin espacios sobrantes (D14).
-- active_name: name_key solo si el registro está Activo; su índice único impide dos Activos con
-- la misma denominación aunque haya dos aprobaciones simultáneas (R-07).
CREATE TABLE color (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    code              VARCHAR(20)  NOT NULL,
    name              VARCHAR(150) NOT NULL,
    name_key          VARCHAR(150) COLLATE utf8mb4_0900_ai_ci NOT NULL,
    group_code        VARCHAR(20)  NOT NULL,
    value             VARCHAR(80)  NULL,
    parent_color_id   BIGINT       NULL,
    valid_from        DATE         NULL,
    valid_to          DATE         NULL,
    status            VARCHAR(20)  NOT NULL,
    protected_record  BOOLEAN      NOT NULL DEFAULT FALSE,
    origin_request_id BIGINT       NULL,
    active_name       VARCHAR(150) COLLATE utf8mb4_0900_ai_ci
        GENERATED ALWAYS AS (CASE WHEN status = 'ACTIVE' THEN name_key ELSE NULL END) STORED,
    CONSTRAINT pk_color PRIMARY KEY (id),
    CONSTRAINT uk_color_code UNIQUE (code),
    CONSTRAINT uk_color_active_name UNIQUE (active_name),
    CONSTRAINT fk_color_group FOREIGN KEY (group_code) REFERENCES color_group (code),
    CONSTRAINT fk_color_parent FOREIGN KEY (parent_color_id) REFERENCES color (id),
    CONSTRAINT fk_color_origin_request FOREIGN KEY (origin_request_id) REFERENCES color_request (id)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE INDEX ix_color_group ON color (group_code);
CREATE INDEX ix_color_parent ON color (parent_color_id);
CREATE INDEX ix_color_status ON color (status);
CREATE INDEX ix_color_name ON color (name);

-- Historial de solo inserción (R-09): la aplicación nunca actualiza ni borra filas.
CREATE TABLE request_history (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    request_id  BIGINT        NOT NULL,
    action      VARCHAR(20)   NOT NULL,
    user_id     VARCHAR(100)  NOT NULL,
    role        VARCHAR(20)   NOT NULL,
    occurred_at DATETIME(6)   NOT NULL,
    from_status VARCHAR(20)   NULL,
    to_status   VARCHAR(20)   NOT NULL,
    comment     VARCHAR(1000) NULL,
    CONSTRAINT pk_request_history PRIMARY KEY (id),
    CONSTRAINT fk_history_request FOREIGN KEY (request_id) REFERENCES color_request (id)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE INDEX ix_request_history_request ON request_history (request_id);

-- Contadores sin huecos: COLOR para los códigos COL- (R-06) y REQUEST para el número de la
-- solicitud (D18). Se leen con SELECT … FOR UPDATE en la transacción que los usa.
CREATE TABLE sequence_counter (
    name       VARCHAR(20) NOT NULL,
    next_value BIGINT      NOT NULL,
    CONSTRAINT pk_sequence_counter PRIMARY KEY (name)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- Respuestas guardadas por Idempotency-Key (R-05).
CREATE TABLE idempotency_record (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    user_id         VARCHAR(100) NOT NULL,
    operation       VARCHAR(200) NOT NULL,
    idem_key        VARCHAR(100) NOT NULL,
    body_hash       CHAR(64)     NOT NULL,
    response_status INT          NOT NULL,
    response_body   JSON         NULL,
    created_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_idempotency_record PRIMARY KEY (id),
    CONSTRAINT uk_idempotency_key UNIQUE (user_id, operation, idem_key)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
