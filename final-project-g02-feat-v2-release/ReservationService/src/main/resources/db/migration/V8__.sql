ALTER TABLE past_reservations
DROP
COLUMN estimated_cleaning_time;

ALTER TABLE past_reservations
DROP
COLUMN estimated_repair_time;

ALTER TABLE past_reservations
DROP
COLUMN required_cleaning;

ALTER TABLE past_reservations
DROP
COLUMN required_repairs;

ALTER TABLE past_reservations
DROP
COLUMN scheduled_end_date;

ALTER TABLE past_reservations
DROP
COLUMN start_date;

ALTER TABLE past_reservations
ALTER
COLUMN cleanliness_notes TYPE VARCHAR(255) USING (cleanliness_notes::VARCHAR(255));

ALTER TABLE past_reservations
ALTER
COLUMN damage_assessment TYPE VARCHAR(255) USING (damage_assessment::VARCHAR(255));

ALTER TABLE past_reservations
    ADD scheduled_end_date date;

UPDATE past_reservations SET scheduled_end_date = '2025-05-03 09:00:00';

ALTER TABLE past_reservations
    ALTER COLUMN scheduled_end_date SET NOT NULL;

ALTER TABLE past_reservations
ALTER
COLUMN staff_notes TYPE VARCHAR(255) USING (staff_notes::VARCHAR(255));

ALTER TABLE past_reservations
    ADD start_date date;

UPDATE past_reservations SET start_date = '2025-05-02 09:00:00';

ALTER TABLE past_reservations
    ALTER COLUMN start_date SET NOT NULL;
