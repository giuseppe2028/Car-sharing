TRUNCATE TABLE
    past_reservations,
    active_reservations,
    past_defect,
    vehicle_note,
    maintenance,
    vehicle,
    car_model
    RESTART IDENTITY CASCADE;

INSERT INTO car_model (id, brand, model, model_year, segment, infotainment_options, safety_features, doors, seating_capacity, luggage_capacity, category, engine_type, transmission, drivetrain, displacement, air_conditioning, price_per_day, created_at)
VALUES
    (1, 'Tesla', 'Y', 2019, 'SUV', ARRAY['Bluetooth','Touchscreen','GPS','RadioWifi'], ARRAY['ABS','Airbag'], 4, 5, 5, 'Luxury', 'ELECTRIC', 'AUTOMATIC', 'FWD', 1800, true, 120, '2025-11-10 23:06:41.799843'),
    (2, 'Toyota', 'Yaris', 2000, 'SUV', ARRAY['Bluetooth','Touchscreen'], ARRAY['Airbag'], 3, 4, 2, 'Family Car', 'DIESEL', 'MANUAL', 'FWD', 1600, true, 60, '2025-11-10 23:24:09.32868'),
    (3, 'Ford', 'Focus', 2010, 'CITY', ARRAY['Bluetooth','Touchscreen','GPS','RadioWifi'], ARRAY['ABS','Airbag'], 4, 6, 4, 'Economy', 'HYBRID', 'MANUAL', 'FWD', 1600, true, 50, '2025-11-10 23:25:45.148811'),
    (4, 'Fiat', 'Panda', 2010, 'SUV', ARRAY['Bluetooth','Touchscreen'], ARRAY['Airbag'], 4, 4, 3, 'CITY', 'PETROL', 'MANUAL', 'FWD', 1600, true, 25, '2025-11-10 23:28:08.828969'),
    (5, 'Ferrari', 'Purosangue', 2006, 'HATCHBACK', ARRAY['Bluetooth','Touchscreen','GPS','RadioWifi'], ARRAY['ABS','Airbag'], 2, 2, 1, 'Special', 'PETROL', 'MANUAL', 'FWD', 3000, true, 200, '2025-11-10 23:30:27.481807'),
    (6, 'Lamborghini', 'Urus', 2015, 'SUV', ARRAY['Bluetooth','Touchscreen','GPS','RadioWifi'], ARRAY['ABS','Airbag'], 6, 2, 3, 'Special', 'DIESEL', 'MANUAL', 'FWD', 2900, true, 400, '2025-11-10 23:31:55.017975');

INSERT INTO vehicle (id, car_model_id, license_plate, vin, kilometers_travelled, pending_cleaning, pending_repairs, minimum_score)
VALUES
    (1, 1, 'AB123CX', '1HGCM82633A123457', 1000, false, false, 4),
    (2, 1, '43r3rr57', '1HGCM82633A123458', 11120, false, false, 4),
    (3, 2, 'AB123CZ', '1HGCM82633A123459', 200, false, false, 2),
    (4, 3, 'AB123CW', '1HGCM82633A123450', 10000, false, false, 4),
    (5, 3, 'AB123CQ', '1HGCM82633A123451', 100000, false, false, 3),
    (6, 4, 'AB123CL', '1HGCM82633A123453', 250000, false, false, 0),
    (7, 5, 'AB123CM', '1HGCM82633A123455', 2000, false, false, 5),
    (8, 6, 'AB123CJ', '1HGCM82633A123444', 10, false, false, 4),
    (9, 4, 'AB123CS', '1HGCM82633A123466', 10000, false, false, 1);

SELECT setval('car_model_seq', 6, true);
SELECT setval('vehicle_seq', 9, true);
SELECT setval('active_reservations_seq', 1, false);
SELECT setval('maintenance_seq', 1, false);
SELECT setval('past_defect_seq', 1, false);
SELECT setval('vehicle_note_seq', 1, false);