CREATE
SEQUENCE IF NOT EXISTS active_reservations_seq START
WITH 1 INCREMENT BY 1;

CREATE
SEQUENCE IF NOT EXISTS car_model_seq START
WITH 1 INCREMENT BY 1;

CREATE
SEQUENCE IF NOT EXISTS maintenance_seq START
WITH 1 INCREMENT BY 1;

CREATE
SEQUENCE IF NOT EXISTS past_defect_seq START
WITH 1 INCREMENT BY 1;

CREATE
SEQUENCE IF NOT EXISTS past_reservations_seq START
WITH 1 INCREMENT BY 1;

CREATE
SEQUENCE IF NOT EXISTS vehicle_note_seq START
WITH 1 INCREMENT BY 1;

CREATE
SEQUENCE IF NOT EXISTS vehicle_seq START
WITH 1 INCREMENT BY 1;

CREATE TABLE active_reservations
(
    id                       BIGINT       NOT NULL,
    created_at               TIMESTAMP WITHOUT TIME ZONE,
    start_date               date         NOT NULL,
    scheduled_end_date       date         NOT NULL,
    pickup_time              TIME         NOT NULL,
    release_date             TIMESTAMP WITHOUT TIME ZONE,
    pickup_address           VARCHAR(255) NOT NULL,
    pickoff_address          VARCHAR(255),
    user_id                  BIGINT       NOT NULL,
    vehicle_id               BIGINT       NOT NULL,
    reservation_status       VARCHAR(255) NOT NULL,
    warning_sent             BOOLEAN,
    pre_pickup_reminder_sent BOOLEAN,
    CONSTRAINT pk_active_reservations PRIMARY KEY (id)
);

CREATE TABLE car_model
(
    id                   BIGINT           NOT NULL DEFAULT nextval('car_model_seq'),
    brand                VARCHAR(255)     NOT NULL,
    model                VARCHAR(255)     NOT NULL,
    model_year           INTEGER          NOT NULL,
    segment              VARCHAR(255)     NOT NULL,
    infotainment_options TEXT[],
    safety_features      TEXT[],
    doors                INTEGER          NOT NULL,
    seating_capacity     INTEGER          NOT NULL,
    luggage_capacity     INTEGER,
    category             VARCHAR(255)     NOT NULL,
    engine_type          VARCHAR(255)     NOT NULL,
    transmission         VARCHAR(255)     NOT NULL,
    drivetrain           VARCHAR(255)     NOT NULL,
    displacement         DOUBLE PRECISION NOT NULL,
    air_conditioning     BOOLEAN,
    price_per_day        DOUBLE PRECISION NOT NULL,
    created_at           TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT pk_car_model PRIMARY KEY (id)
);

CREATE TABLE maintenance
(
    id                         BIGINT       NOT NULL DEFAULT nextval('maintenance_seq'),
    vehicle_id                 BIGINT       NOT NULL,
    request_date               TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    end_date                   TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    scheduled_maintenance_date TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    description                VARCHAR(255) NOT NULL,
    CONSTRAINT pk_maintenance PRIMARY KEY (id)
);

CREATE TABLE past_defect
(
    id          BIGINT       NOT NULL DEFAULT nextval('past_defect_seq'),
    vehicle_id  BIGINT,
    defect_date TIMESTAMP WITHOUT TIME ZONE,
    description VARCHAR(255) NOT NULL,
    CONSTRAINT pk_pastdefect PRIMARY KEY (id)
);

CREATE TABLE past_reservations
(
    id                     BIGINT       NOT NULL DEFAULT nextval('past_reservations_seq'),
    created_at             TIMESTAMP WITHOUT TIME ZONE,
    start_date             TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    scheduled_end_date     TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    delivered_date         TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    pickup_address         VARCHAR(255) NOT NULL,
    dropoff_address        VARCHAR(255) NOT NULL,
    user_id                BIGINT       NOT NULL,
    vehicle_id             BIGINT       NOT NULL,
    vehicle_evaluation     INTEGER,
    reservation_status     VARCHAR(255) NOT NULL,
    evaluation_description VARCHAR(255),
    CONSTRAINT pk_past_reservations PRIMARY KEY (id)
);

CREATE TABLE vehicle
(
    id                   BIGINT       NOT NULL DEFAULT nextval('vehicle_seq'),
    car_model_id         BIGINT,
    license_plate        VARCHAR(20)  NOT NULL,
    vin                  VARCHAR(17)  NOT NULL,
    availability         VARCHAR(255) NOT NULL,
    kilometers_travelled DOUBLE PRECISION,
    pending_cleaning     BOOLEAN,
    pending_repairs      BOOLEAN,
    minimum_score        INTEGER      NOT NULL,
    CONSTRAINT pk_vehicle PRIMARY KEY (id)
);

CREATE TABLE vehicle_note
(
    id         BIGINT       NOT NULL DEFAULT nextval('vehicle_note_seq'),
    vehicle_id BIGINT,
    note_date  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    note       VARCHAR(255) NOT NULL,
    author     VARCHAR(255) NOT NULL,
    CONSTRAINT pk_vehiclenote PRIMARY KEY (id)
);

ALTER TABLE vehicle
    ADD CONSTRAINT uc_vehicle_license_plate UNIQUE (license_plate);

ALTER TABLE vehicle
    ADD CONSTRAINT uc_vehicle_vin UNIQUE (vin);

ALTER TABLE active_reservations
    ADD CONSTRAINT FK_ACTIVE_RESERVATIONS_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicle (id);

ALTER TABLE maintenance
    ADD CONSTRAINT FK_MAINTENANCE_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicle (id);

ALTER TABLE past_defect
    ADD CONSTRAINT FK_PASTDEFECT_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicle (id);

ALTER TABLE past_reservations
    ADD CONSTRAINT FK_PAST_RESERVATIONS_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicle (id);

ALTER TABLE vehicle_note
    ADD CONSTRAINT FK_VEHICLENOTE_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicle (id);

ALTER TABLE vehicle
    ADD CONSTRAINT FK_VEHICLE_ON_CAR_MODEL FOREIGN KEY (car_model_id) REFERENCES car_model (id);