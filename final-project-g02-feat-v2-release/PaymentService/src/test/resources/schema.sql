CREATE SEQUENCE IF NOT EXISTS outbox_payment_order_seq
    START WITH 1
    INCREMENT BY 1;

CREATE SEQUENCE IF NOT EXISTS payment_order_seq
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS payment_order
(
    id              BIGINT           NOT NULL,
    reservation_id  BIGINT           NOT NULL,
    amount          DOUBLE PRECISION NOT NULL,
    currency        VARCHAR(255)     NOT NULL,
    status          VARCHAR(255)     NOT NULL,
    payment_system  VARCHAR(255),
    paypal_order_id VARCHAR(255),
    customer_id     BIGINT,
    created_at      TIMESTAMP WITHOUT TIME ZONE,
    billing_address VARCHAR(255),
    country         VARCHAR(255),
    zip_code        VARCHAR(255),
    CONSTRAINT pk_payment_order PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS paypal_outbox_events
(
    id             BIGINT       NOT NULL,
    created_at     TIMESTAMP WITHOUT TIME ZONE,
    paypal_token   VARCHAR(255) NOT NULL,
    payer_id       VARCHAR(255) NOT NULL,
    reservation_id BIGINT       NOT NULL,
    status         VARCHAR(255) NOT NULL,
    CONSTRAINT pk_paypal_outbox_events PRIMARY KEY (id)
);
