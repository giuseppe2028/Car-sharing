-- SEQUENZE
CREATE SEQUENCE active_reservations_seq START WITH 1 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;

CREATE SEQUENCE car_model_seq START WITH 1 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;

CREATE SEQUENCE maintenance_seq START WITH 1 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;

CREATE SEQUENCE past_defect_seq START WITH 1 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;

CREATE SEQUENCE past_reservations_seq START WITH 1 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;

CREATE SEQUENCE vehicle_note_seq START WITH 1 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;

CREATE SEQUENCE vehicle_seq START WITH 1 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;

-- TABELLE
CREATE TABLE IF NOT EXISTS car_model (
                                         id BIGINT PRIMARY KEY DEFAULT nextval('car_model_seq'),
                                         air_conditioning BOOLEAN,
                                         brand VARCHAR(255) NOT NULL,
                                         category VARCHAR(255) NOT NULL,
                                         created_at TIMESTAMP(6),
                                         price_per_day DOUBLE PRECISION NOT NULL,
                                         displacement DOUBLE PRECISION NOT NULL,
                                         doors INTEGER NOT NULL,
                                         drivetrain VARCHAR(255) NOT NULL,
                                         engine_type VARCHAR(255) NOT NULL,
                                         infotainment_options VARCHAR(255)[],
                                         luggage_capacity INTEGER,
                                         model VARCHAR(255) NOT NULL,
                                         model_year INTEGER NOT NULL,
                                         safety_features VARCHAR(255)[],
                                         seating_capacity INTEGER NOT NULL,
                                         segment VARCHAR(255),
                                         transmission VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS vehicle (
                                       id BIGINT PRIMARY KEY DEFAULT nextval('vehicle_seq'),
                                       availability VARCHAR(255) NOT NULL,
                                       kilometers_travelled DOUBLE PRECISION,
                                       license_plate VARCHAR(20) NOT NULL UNIQUE,
                                       minimum_score INTEGER NOT NULL,
                                       pending_cleaning BOOLEAN,
                                       pending_repairs BOOLEAN,
                                       vin VARCHAR(17) NOT NULL UNIQUE,
                                       car_model_id BIGINT REFERENCES car_model
);

CREATE TABLE IF NOT EXISTS active_reservations (
                                                   id BIGINT PRIMARY KEY DEFAULT nextval('active_reservations_seq'),
                                                   created_at TIMESTAMP(6),
                                                   pickoff_address VARCHAR(255),
                                                   pickup_address VARCHAR(255) NOT NULL,
                                                   release_date TIMESTAMP(6),
                                                   scheduled_end_date TIMESTAMP(6) NOT NULL,
                                                   reservation_status VARCHAR(255) NOT NULL CHECK (reservation_status IN ('COMPLETED', 'DELETED', 'PENDING')),
                                                   start_date TIMESTAMP(6) NOT NULL,
                                                   user_id BIGINT NOT NULL,
                                                   vehicle_id BIGINT NOT NULL REFERENCES vehicle
);

CREATE TABLE IF NOT EXISTS maintenance (
                                           id BIGINT PRIMARY KEY DEFAULT nextval('maintenance_seq'),
                                           description VARCHAR(255) NOT NULL,
                                           end_date TIMESTAMP(6),
                                           request_date TIMESTAMP(6) NOT NULL,
                                           scheduled_maintenance_date TIMESTAMP(6) NOT NULL,
                                           status VARCHAR(255) CHECK (status IN ('COMPLETED', 'ONGOING', 'PENDING')),
                                           vehicle_id BIGINT NOT NULL REFERENCES vehicle
);

CREATE TABLE IF NOT EXISTS past_reservations (
                                                 id BIGINT PRIMARY KEY DEFAULT nextval('past_reservations_seq'),
                                                 created_at TIMESTAMP(6),
                                                 delivered_date TIMESTAMP(6) NOT NULL,
                                                 evaluation_description VARCHAR(255),
                                                 dropoff_address VARCHAR(255) NOT NULL,
                                                 pickup_address VARCHAR(255) NOT NULL,
                                                 scheduled_end_date TIMESTAMP(6) NOT NULL,
                                                 start_date TIMESTAMP(6) NOT NULL,
                                                 reservation_status VARCHAR(255) NOT NULL CHECK (reservation_status IN ('COMPLETED', 'DELETED', 'PENDING')),
                                                 user_id BIGINT NOT NULL,
                                                 vehicle_evaluation INTEGER,
                                                 vehicle_id BIGINT NOT NULL REFERENCES vehicle
);

CREATE TABLE IF NOT EXISTS past_defect (
                                           id BIGINT PRIMARY KEY DEFAULT nextval('past_defect_seq'),
                                           defect_date TIMESTAMP(6),
                                           description VARCHAR(255) NOT NULL,
                                           vehicle_id BIGINT REFERENCES vehicle
);

CREATE TABLE IF NOT EXISTS vehicle_note (
                                            id BIGINT PRIMARY KEY DEFAULT nextval('vehicle_note_seq'),
                                            author VARCHAR(255) NOT NULL,
                                            note VARCHAR(255) NOT NULL,
                                            note_date TIMESTAMP(6) NOT NULL,
                                            vehicle_id BIGINT REFERENCES vehicle
);
