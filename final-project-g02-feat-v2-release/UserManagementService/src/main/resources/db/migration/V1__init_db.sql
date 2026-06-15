create sequence user_info_seq increment by 1;
alter sequence user_info_seq owner to user2;

CREATE TABLE IF NOT EXISTS user_info
(
    id                BIGINT       NOT NULL DEFAULT nextval('user_info_seq'),
    username          VARCHAR(255) NOT NULL,
    name              VARCHAR(255) NOT NULL,
    surname           VARCHAR(255) NOT NULL,
    mail              VARCHAR(255) NOT NULL,
    driving_license   VARCHAR(255) NOT NULL,
    birthdate         TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    role              VARCHAR(255) NOT NULL,
    reliability_score INTEGER      NOT NULL,
    num_rentals       BIGINT       NOT NULL,
    billing_address          VARCHAR(255),
    country         VARCHAR(255) ,
    zip_code        VARCHAR(255) ,
    CONSTRAINT pk_user_info PRIMARY KEY (id)
);

alter table user_info owner to user2;
