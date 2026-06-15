ALTER TABLE tracking_map_data
    ADD month INTEGER;

ALTER TABLE tracking_map_data
    ADD year INTEGER;

ALTER TABLE tracking_map_data
    ALTER COLUMN month SET NOT NULL;

ALTER TABLE tracking_map_data
    ALTER COLUMN year SET NOT NULL;

ALTER TABLE tracking_map_data
    DROP COLUMN date;