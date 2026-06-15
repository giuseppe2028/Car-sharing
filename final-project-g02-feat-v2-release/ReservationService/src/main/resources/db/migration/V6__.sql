ALTER TABLE past_reservations ADD COLUMN kilometers_driven DOUBLE PRECISION;
ALTER TABLE past_reservations ADD COLUMN final_kilometers DOUBLE PRECISION;
ALTER TABLE past_reservations ADD COLUMN cleanliness_score INTEGER;
ALTER TABLE past_reservations ADD COLUMN cleanliness_notes VARCHAR(500);
ALTER TABLE past_reservations ADD COLUMN damage_assessment VARCHAR(500);
ALTER TABLE past_reservations ADD COLUMN has_damage BOOLEAN DEFAULT FALSE;
ALTER TABLE past_reservations ADD COLUMN required_cleaning BOOLEAN DEFAULT FALSE;
ALTER TABLE past_reservations ADD COLUMN required_repairs BOOLEAN DEFAULT FALSE;
ALTER TABLE past_reservations ADD COLUMN estimated_cleaning_time INTEGER;
ALTER TABLE past_reservations ADD COLUMN estimated_repair_time INTEGER;
ALTER TABLE past_reservations ADD COLUMN staff_notes VARCHAR(1000);

ALTER TABLE Vehicle ADD COLUMN next_available_date date;