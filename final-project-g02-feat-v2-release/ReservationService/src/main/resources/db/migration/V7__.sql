ALTER TABLE active_reservations
    ADD requested_car_model_id BIGINT;

UPDATE active_reservations SET requested_car_model_id = 1;

ALTER TABLE active_reservations
    ALTER COLUMN requested_car_model_id SET NOT NULL;

ALTER TABLE active_reservations
    ADD CONSTRAINT FK_ACTIVE_RESERVATIONS_ON_REQUESTED_CAR_MODEL FOREIGN KEY (requested_car_model_id) REFERENCES car_model (id);

ALTER TABLE vehicle
DROP
COLUMN availability;

ALTER TABLE vehicle
DROP
COLUMN next_available_date;

ALTER TABLE active_reservations
    ALTER COLUMN vehicle_id DROP NOT NULL;