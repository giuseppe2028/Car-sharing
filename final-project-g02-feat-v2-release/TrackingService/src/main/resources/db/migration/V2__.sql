ALTER TABLE tracking_data
    ADD fuel DOUBLE PRECISION;

ALTER TABLE tracking_data
    ADD guide_style INTEGER;

ALTER TABLE tracking_data
    ADD speed DOUBLE PRECISION;

ALTER TABLE tracking_data
    ALTER COLUMN fuel SET NOT NULL;

ALTER TABLE tracking_data
    ALTER COLUMN guide_style SET NOT NULL;

ALTER TABLE tracking_data
    ALTER COLUMN speed SET NOT NULL;