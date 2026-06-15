-- Reset sequences to start from 1
SELECT setval('car_model_seq', 1, false);
SELECT setval('vehicle_seq', 1, false);
SELECT setval('maintenance_seq', 1, false);
SELECT setval('vehicle_note_seq', 1, false);
SELECT setval('past_defect_seq', 1, false);
SELECT setval('active_reservations_seq', 1, false);
SELECT setval('past_reservations_seq', 1, false);

-- Insert car models with explicit IDs
INSERT INTO car_model (id, air_conditioning, brand, category, created_at, price_per_day, displacement, doors, drivetrain, engine_type, luggage_capacity, model, model_year, seating_capacity, transmission, segment, infotainment_options, safety_features)
VALUES
    (1, true, 'Toyota', 'Travel', '2023-10-01', 50.0, 2.0, 4, 'AWD', 'DIESEL', 5, 'Panda', 2023, 5, 'MANUAL', 'SUV', ARRAY['Bluetooth', 'Navigation', 'Apple CarPlay', 'Android Auto'], ARRAY['Airbag1', 'Airbag2', 'ABS', 'Traction Control']),
    (2, true, 'Tesla', 'Family', '2023-10-01', 50.0, 2.0, 4, 'AWD', 'DIESEL', 5, 'Model X', 2018, 5, 'MANUAL', 'SUV', ARRAY['Bluetooth', 'Apple CarPlay', 'Android Auto', 'Wifi'], ARRAY['Airbag1', 'Airbag2', 'Traction Control']),
    (3, true, 'Ford', 'Urban', '2024-01-15', 45.0, 1.6, 4, 'FWD', 'PETROL', 4, 'Focus', 2022, 5, 'AUTOMATIC', 'HATCHBACK', ARRAY['Bluetooth', 'Navigation'], ARRAY['Airbag1', 'ABS', 'Lane Assist']),
    (4, false, 'Fiat', 'Economy', '2024-02-20', 30.0, 1.2, 2, 'FWD', 'PETROL', 2, '500', 2021, 4, 'MANUAL', 'CITY', ARRAY['Bluetooth'], ARRAY['Airbag1', 'Airbag2']),
    (5, true, 'BMW', 'Luxury', '2023-12-01', 90.0, 3.0, 4, 'AWD', 'HYBRID', 5, 'X5', 2024, 5, 'AUTOMATIC', 'SUV', ARRAY['Bluetooth', 'Navigation', 'Wifi', 'Apple CarPlay'], ARRAY['Airbag1', 'Airbag2', 'ABS', 'Traction Control', 'Lane Assist']),
    (6, true, 'Volkswagen', 'Family', '2024-03-10', 55.0, 1.8, 4, 'FWD', 'PETROL', 5, 'Golf', 2023, 5, 'MANUAL', 'HATCHBACK', ARRAY['Bluetooth', 'Navigation', 'Apple CarPlay'], ARRAY['Airbag1', 'Airbag2', 'ABS']),
    (7, true, 'Hyundai', 'Urban', '2024-04-01', 40.0, 1.4, 4, 'FWD', 'PETROL', 4, 'i20', 2022, 5, 'AUTOMATIC', 'CITY', ARRAY['Bluetooth', 'Android Auto'], ARRAY['Airbag1', 'ABS']),
    (8, true, 'Mercedes', 'Luxury', '2023-12-15', 95.0, 2.5, 4, 'AWD', 'HYBRID', 6, 'GLC', 2024, 5, 'AUTOMATIC', 'SUV', ARRAY['Bluetooth', 'Navigation', 'Wifi', 'Apple CarPlay', 'Android Auto'], ARRAY['Airbag1', 'Airbag2', 'ABS', 'Traction Control', 'Lane Assist']),
    (9, false, 'Dacia', 'Economy', '2024-01-01', 28.0, 1.0, 4, 'FWD', 'PETROL', 3, 'Sandero', 2021, 5, 'MANUAL', 'HATCHBACK', ARRAY['Bluetooth'], ARRAY['Airbag1', 'Airbag2']),
    (10, true, 'Kia', 'Family', '2024-03-20', 48.0, 1.6, 4, 'FWD', 'HYBRID', 5, 'Sportage', 2023, 5, 'AUTOMATIC', 'SUV', ARRAY['Bluetooth', 'Navigation', 'Apple CarPlay'], ARRAY['Airbag1', 'Airbag2', 'ABS', 'Traction Control']);

-- Insert vehicles with explicit IDs
INSERT INTO vehicle (id, car_model_id, license_plate, vin, availability, kilometers_travelled, pending_cleaning, pending_repairs, minimum_score)
VALUES
    (1, 1, 'AB123CX', '1HGCM82633A123457', 'AVAILABLE', 15000.5, TRUE, FALSE, 5),
    (2, 2, 'AB123CE', '1HGCM82633A123458', 'RENTED', 15.5, FALSE, TRUE, 5),
    (3, 3, 'AB123CF', '1HGCM82633A123459', 'UNDER_MAINTENANCE', 45000.5, FALSE, FALSE, 5),
    (4, 4, 'AB123CG', '1HGCM82633A123450', 'AVAILABLE', 75000.5, TRUE, FALSE, 2),
    (5, 5, 'AB123CH', '1HGCM82633A123451', 'RENTED', 8000.5, TRUE, TRUE, 4),
    (6, 6, 'AB123CI', '1HGCM82633A123452', 'AVAILABLE', 90000.5, FALSE, FALSE, 3),
    (7, 1, 'AB123CJ', '1HGCM82633A123453', 'RENTED', 15000.5, TRUE, FALSE, 5),
    (8, 2, 'CD456AA', '1HGCM82633A123460', 'AVAILABLE', 32000.0, FALSE, FALSE, 4),
    (9, 3, 'CD456AB', '1HGCM82633A123461', 'RENTED', 10000.0, TRUE, FALSE, 2),
    (10, 4, 'CD456AC', '1HGCM82633A123462', 'UNDER_MAINTENANCE', 55000.0, TRUE, TRUE, 4),
    (11, 4, 'CD456AD', '1HGCM82633A123463', 'AVAILABLE', 7500.0, FALSE, FALSE, 1);

-- Insert maintenance records with explicit IDs
INSERT INTO maintenance (id, vehicle_id, request_date, end_date, scheduled_maintenance_date, description)
VALUES
    (1, 1, '2025-04-01', '2025-04-02', '2025-04-01', 'Cambio olio e filtro'),
    (2, 2, '2025-05-01', '2025-05-05', '2025-05-10', 'Sostituzione pastiglie freno'),
    (3, 3, '2025-03-15', '2025-03-16', '2025-03-15', 'Cambio pneumatici'),
    (4, 2, '2025-04-05', '2025-04-06', '2025-04-10', 'Controllo freni'),
    (5, 1, '2025-04-01', '2025-04-02', '2025-04-15', 'Controllo batteria');

-- Insert vehicle notes with explicit IDs
INSERT INTO vehicle_note (id, author, note, note_date, vehicle_id)
VALUES
    (1, 'Stefano', 'Macchia sul sedile', '2023-10-01', 1),
    (2, 'Peppe', 'Macchia sul manubrio', '2023-10-01', 1),
    (3, 'Anna', 'Graffio sulla portiera destra', '2024-12-01', 2),
    (4, 'Luca', 'Odore strano nell''abitacolo', '2025-01-10', 2),
    (5, 'Maria', 'Tappetini sporchi', '2024-11-20', 3);

-- Insert past defects with explicit IDs
INSERT INTO past_defect (id, defect_date, description, vehicle_id)
VALUES
    (1, '2025-04-01', 'Broken glass', 3),
    (2, '2025-04-01', 'Broken finestrino', 1),
    (3, '2024-10-01', 'Specchietto rotto', 2),
    (4, '2024-11-12', 'Fanale posteriore non funzionante', 1),
    (5, '2025-03-20', 'Tergicristallo rotto', 2);

-- Insert active reservations with explicit IDs
/*INSERT INTO active_reservations (id, start_date, scheduled_end_date, release_date, pickup_address, pickoff_address, user_id, vehicle_id, created_at, reservation_status, warning_sent, pre_pickup_reminder_sent, pickup_time)
VALUES
    (1, '2025-04-27', '2025-04-28', NULL, 'Milano', 'Torino', 1, 1, CURRENT_TIMESTAMP, 'PENDING', false, false, '10:00:00'),
    (2, '2025-04-27', '2025-04-28', NULL, 'Milano', 'Milano', 1, 1, CURRENT_TIMESTAMP, 'PENDING', false, false, '14:30:00'),
    (3, '2025-04-27', '2025-04-28', NULL, 'Milano', 'Torino', 1, 3, CURRENT_TIMESTAMP, 'PENDING', false, false, '09:00:00'),
    (4, '2025-04-27', '2025-04-28', NULL, 'Torino', 'Milano', 1, 3, CURRENT_TIMESTAMP, 'PENDING', false, false, '16:00:00'),
    (5, '2025-04-27', '2025-04-28', NULL, 'Milano', 'Torino', 1, 3, CURRENT_TIMESTAMP, 'PENDING', false, false, '11:30:00'),
    (6, '2025-04-27', '2025-04-28', NULL, 'Milano', 'Torino', 1, 1, CURRENT_TIMESTAMP, 'PENDING', false, false, '08:00:00'),
    (7, '2025-04-27', '2025-04-28', NULL, 'Torino', 'Milano', 1, 2, CURRENT_TIMESTAMP, 'PENDING', false, false, '13:00:00'),
    (8, '2025-04-27', '2025-04-28', NULL, 'Milano', 'Torino', 1, 2, CURRENT_TIMESTAMP, 'PENDING', false, false, '15:30:00'),
    (9, '2025-04-27', '2025-04-28', NULL, 'Milano', 'Torino', 1, 3, CURRENT_TIMESTAMP, 'PENDING', false, false, '12:00:00'),
    (10, '2025-04-27', '2025-04-28', NULL, 'Milano', 'Torino', 1, 2, CURRENT_TIMESTAMP, 'PENDING', false, false, '17:00:00'),
    (11, '2025-04-27', '2025-04-28', NULL, 'Milano', 'Torino', 1, 3, CURRENT_TIMESTAMP, 'PENDING', false, false, '09:30:00');
*/
-- Insert past reservations with explicit IDs
INSERT INTO past_reservations (id, start_date, scheduled_end_date, delivered_date, pickup_address, dropoff_address, user_id, vehicle_id, vehicle_evaluation, reservation_status, evaluation_description, created_at)
VALUES
    (1, '2025-03-10 14:00:00', '2025-03-12 14:00:00', '2025-03-12 13:00:00', 'Torino', 'Milano', 1, 2, 4, 'COMPLETED', 'The car was in excellent condition. Smooth ride!', CURRENT_TIMESTAMP),
    (2, '2025-03-15 09:00:00', '2025-03-16 09:00:00', '2025-03-16 08:30:00', 'Milano', 'Torino', 1, 3, 3, 'COMPLETED', 'Good vehicle, but the air conditioning was not so great.', CURRENT_TIMESTAMP);

-- Update sequences to continue from the last inserted ID
SELECT setval('car_model_seq', (SELECT MAX(id) FROM car_model));
SELECT setval('vehicle_seq', (SELECT MAX(id) FROM vehicle));
SELECT setval('maintenance_seq', (SELECT MAX(id) FROM maintenance));
SELECT setval('vehicle_note_seq', (SELECT MAX(id) FROM vehicle_note));
SELECT setval('past_defect_seq', (SELECT MAX(id) FROM past_defect));
SELECT setval('active_reservations_seq', (SELECT MAX(id) FROM active_reservations));
SELECT setval('past_reservations_seq', (SELECT MAX(id) FROM past_reservations));