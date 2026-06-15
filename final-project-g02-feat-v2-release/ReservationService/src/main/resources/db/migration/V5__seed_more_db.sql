INSERT INTO car_model (air_conditioning, brand, category, created_at, price_per_day, displacement, doors, drivetrain, engine_type, luggage_capacity, model, model_year, seating_capacity, transmission, segment, infotainment_options, safety_features)
VALUES
    (true, 'Audi', 'Luxury', '2024-05-10', 100.0, 2.0, 4, 'AWD', 'PETROL', 5, 'Q7', 2024, 5, 'AUTOMATIC', 'SUV', ARRAY['Bluetooth', 'Navigation', 'Wifi'], ARRAY['Airbag1', 'ABS', 'Traction Control']),
    (true, 'Peugeot', 'Family', '2024-02-18', 42.0, 1.6, 4, 'FWD', 'DIESEL', 4, '308', 2022, 5, 'MANUAL', 'HATCHBACK', ARRAY['Bluetooth', 'Apple CarPlay'], ARRAY['Airbag1', 'Airbag2']),
    (false, 'Renault', 'Economy', '2024-01-25', 29.0, 1.2, 4, 'FWD', 'PETROL', 3, 'Clio', 2021, 5, 'MANUAL', 'CITY', ARRAY['Bluetooth'], ARRAY['Airbag1']),
    (true, 'Jeep', 'Travel', '2023-12-20', 65.0, 2.4, 4, 'AWD', 'PETROL', 5, 'Compass', 2023, 5, 'AUTOMATIC', 'SUV', ARRAY['Bluetooth', 'Navigation'], ARRAY['Airbag1', 'Traction Control']),
    (true, 'Opel', 'Urban', '2024-03-12', 38.0, 1.4, 4, 'FWD', 'PETROL', 3, 'Corsa', 2022, 5, 'MANUAL', 'CITY', ARRAY['Bluetooth', 'Android Auto'], ARRAY['Airbag1', 'ABS']);


INSERT INTO maintenance (vehicle_id, request_date, end_date, scheduled_maintenance_date, description)
VALUES
    (7, '2025-06-01', '2025-06-02', '2025-06-10', 'Controllo motore'),
    (8, '2025-06-02', '2025-06-05', '2025-06-02', 'Sostituzione batteria'),
    (9, '2025-06-03', '2025-06-04', '2025-06-15', 'Riparazione freni'),
    (10, '2025-06-04', '2025-06-06', '2025-06-04', 'Cambio pneumatici'),
    (11, '2025-06-05', '2025-06-06', '2025-06-20', 'Tagliando completo'),
(1,  '2025-06-10', '2025-06-11', '2025-06-10', 'Cambio olio e filtro'),
(2,  '2025-06-12', '2025-06-13',         '2025-06-18', 'Sostituzione pastiglie freno'),
(3,  '2025-06-14', '2025-06-15', '2025-06-14', 'Allineamento ruote'),
(4,  '2025-06-16', '2025-06-17',         '2025-06-25', 'Controllo sospensioni'),
(5,  '2025-06-18', '2025-06-19',         '2025-06-22', 'Diagnosi elettronica'),
(6,  '2025-06-20', '2025-06-21', '2025-06-20', 'Sostituzione filtro abitacolo'),
(7,  '2025-07-01', '2025-07-12',         '2025-07-05', 'Ricarica clima'),
(8,  '2025-07-03', '2025-07-03', '2025-07-03', 'Bilanciatura pneumatici'),
(9,  '2025-07-05', '2025-07-12',         '2025-07-12', 'Controllo impianto frenante'),
(10, '2025-07-08', '2025-07-09', '2025-07-08', 'Sostituzione batteria'),
(11, '2025-07-10', '2025-07-12',         '2025-07-18', 'Tagliando periodico'),
(2,  '2025-07-12', '2025-07-12', '2025-07-12', 'Aggiornamento software centralina'),
(4,  '2025-07-15', '2025-07-17',         '2025-07-22', 'Sostituzione dischi freno'),
(6,  '2025-07-18', '2025-07-19', '2025-07-18', 'Sostituzione candele'),
(8,  '2025-07-20', '2025-07-22',         '2025-07-27', 'Verifica perdite olio');

INSERT INTO vehicle_note (author, note, note_date, vehicle_id)
VALUES
    ('Marco', 'Sedile posteriore leggermente rovinato', '2025-01-15', 7),
    ('Giulia', 'Parabrezza con piccolo graffio', '2025-02-01', 8),
    ('Alessandro', 'Odore di fumo in abitacolo', '2025-03-05', 9),
    ('Sara', 'Gomme anteriori usurate', '2025-04-10', 10),
    ('Paolo', 'Radio non funzionante', '2025-05-20', 11),
    ('Stefano',  'Segni di usura leva cambio',      '2025-06-11', 1),
    ('Marta',    'Tappetini da sostituire',         '2025-06-12', 2),
    ('Gianni',   'Leggero tremolio a 130 km/h',     '2025-06-13', 3),
    ('Elisa',    'Display infotainment intermittente','2025-06-14', 4),
    ('Paolo',    'Rumore plastica lato passeggero', '2025-06-15', 5),
    ('Chiara',   'Sedile guida cigola',             '2025-06-16', 6),
    ('Roberto',  'Cofano con piccoli swirl',        '2025-06-17', 7),
    ('Irene',    'Odore persistente di umidità',    '2025-06-18', 8),
    ('Luca',     'Porta posteriore chiude male',    '2025-06-19', 9),
    ('Angela',   'Guarnizione bagagliaio usurata',  '2025-06-20', 10),
    ('Franco',   'Frenata leggermente lunga',       '2025-06-21', 11),
    ('Valeria',  'Macchia su sedile passeggero',    '2025-07-02', 7),
    ('Davide',   'Specchietto interno allentato',   '2025-07-03', 8),
    ('Serena',   'Graffio leggero paraurti post.',  '2025-07-04', 9),
    ('Alberto',  'Rumore da ruota anteriore dx',    '2025-07-05', 10);

INSERT INTO past_defect (defect_date, description, vehicle_id)
VALUES
    ('2024-12-01', 'Specchietto retrovisore rotto', 7),
    ('2025-01-10', 'Ammaccatura cofano', 8),
    ('2025-02-18', 'Pneumatico scoppiato', 9),
    ('2025-03-25', 'Fanale anteriore rotto', 10),
    ('2025-04-15', 'Guarnizione finestrino usurata', 11),
    ('2025-01-22', 'Paraurti anteriore graffiato', 1),
    ('2025-02-03', 'Maniglia porta interna rotta', 2),
    ('2025-02-25', 'Crepa parabrezza (riparata)',  3),
    ('2025-03-08', 'Copricerchio mancante',        4),
    ('2025-03-19', 'Danno minore sottoporta',      5),
    ('2025-04-07', 'Fendinebbia non funzionante',  6),
    ('2025-04-21', 'Segni di corrosione lieve',    7),
    ('2025-05-02', 'Logo posteriore staccato',     8),
    ('2025-05-14', 'Guasto sensore ABS',           9),
    ('2025-05-26', 'Cavo freno a mano usurato',    10),
    ('2025-06-03', 'Supporto targa rotto',         11),
    ('2025-06-09', 'Danno lievissimo passaruota',  1),
    ('2025-06-19', 'Gancio traino ossidato',       2),
    ('2025-06-28', 'Serratura cofano dura',        3),
    ('2025-07-01', 'Sonda lambda da sostituire',   4);

INSERT INTO active_reservations (id, start_date, scheduled_end_date, release_date, pickup_address, pickoff_address, user_id, vehicle_id, created_at, reservation_status, pickup_time, warning_sent, pre_pickup_reminder_sent, reassignment_required)
VALUES
    (1, '2025-10-10 09:00:00', '2025-10-12 09:00:00', NULL, 'Torino', 'Milano', 1, 1, CURRENT_TIMESTAMP, 'PENDING', '10:00:00', false, false, false);
   /* (13, '2025-06-15 08:00:00', '2025-06-18 08:00:00', NULL, 'Napoli', 'Roma', 3, 8, CURRENT_TIMESTAMP, 'PENDING', '12:00:00',  false, false, false),
    (14, '2025-06-20 14:00:00', '2025-06-22 14:00:00', NULL, 'Firenze', 'Bologna', 4, 9, CURRENT_TIMESTAMP, 'PENDING', '12:00:00',  false, false, false),
    (15, '2025-06-25 10:00:00', '2025-06-27 10:00:00', NULL, 'Genova', 'Torino', 5, 10, CURRENT_TIMESTAMP, 'PENDING', '11:00:00',  false, false, false),
    (16, '2025-06-30 12:00:00', '2025-07-02 12:00:00', NULL, 'Verona', 'Milano', 6, 11, CURRENT_TIMESTAMP, 'PENDING', '18:00:00',  false, false, false),
    (17, '2025-07-02 09:00:00', '2025-07-04 09:00:00', NULL, 'Torino',  'Milano', 14, 1,  CURRENT_TIMESTAMP, 'PENDING', '17:00:00',  false, false, false),
    (18, '2025-07-03 10:30:00', '2025-07-06 10:30:00', NULL, 'Milano',  'Bergamo',15, 2,  CURRENT_TIMESTAMP, 'PENDING', '16:00:00',  false, false, false),
    (19, '2025-07-04 08:00:00', '2025-07-07 08:00:00', NULL, 'Roma',    'Firenze',16, 3,  CURRENT_TIMESTAMP, 'PENDING', '15:00:00',  false, false, false),
    (20, '2025-07-05 13:00:00', '2025-07-08 13:00:00', NULL, 'Bologna', 'Modena', 17, 4,  CURRENT_TIMESTAMP, 'PENDING', '14:00:00',  false, false, false),
    (21,'2025-07-06 16:00:00', '2025-07-09 16:00:00', NULL, 'Genova',  'Torino', 18, 5,  CURRENT_TIMESTAMP, 'PENDING', '13:00:00',  false, false, false),
    (22, '2025-07-07 11:15:00', '2025-07-10 11:15:00', NULL, 'Verona',  'Vicenza',19, 6,  CURRENT_TIMESTAMP, 'PENDING', '12:00:00',  false, false, false),
    (23, '2025-07-08 09:45:00', '2025-07-10 18:00:00', '2025-07-10 17:20:00', 'Padova',  'Venezia', 20, 7,  CURRENT_TIMESTAMP, 'PENDING', '12:00:00',  false, false, false),
    (24, '2025-07-09 07:30:00', '2025-07-12 07:30:00', NULL,                 'Trieste', 'Udine',   21, 8,  CURRENT_TIMESTAMP, 'PENDING', '11:00:00',  false, false, false),
    (25,'2025-07-10 12:00:00', '2025-07-13 12:00:00', NULL,                 'Parma',   'Reggio Emilia', 22, 9, CURRENT_TIMESTAMP, 'PENDING', '10:00:00',  false, false, false),
    (26,'2025-07-11 15:30:00', '2025-07-14 15:30:00', NULL,                 'Pisa',    'Livorno', 23, 10, CURRENT_TIMESTAMP, 'PENDING', '16:00:00',  false, false, false),
    (27,'2025-07-12 10:00:00', '2025-07-15 10:00:00', NULL,                 'Perugia', 'Arezzo',  24, 11, CURRENT_TIMESTAMP, 'PENDING', '15:00:00',  false, false, false),
    (28,'2025-07-13 09:00:00', '2025-07-15 20:00:00', '2025-07-15 19:10:00','Como',    'Lecco',   25, 1,  CURRENT_TIMESTAMP, 'PENDING', '14:00:00',  false, false, false),
    (29,'2025-07-14 14:00:00', '2025-07-17 14:00:00', NULL,                 'Lecce',   'Bari',    26, 2,  CURRENT_TIMESTAMP, 'PENDING', '13:00:00',  false, false, false),
    (30,'2025-07-15 08:30:00', '2025-07-18 08:30:00', NULL,                 'Cagliari','Sassari', 27, 3,  CURRENT_TIMESTAMP, 'PENDING', '12:00:00', false, false, false ),
    (31,'2025-07-16 18:00:00', '2025-07-19 18:00:00', NULL,                 'Messina', 'Catania', 28, 4,  CURRENT_TIMESTAMP, 'PENDING', '11:00:00', false, false, false);*/

INSERT INTO past_reservations (id, start_date, scheduled_end_date, delivered_date, pickup_address, dropoff_address, user_id, vehicle_id, vehicle_evaluation, reservation_status, evaluation_description, created_at)
VALUES
    (8,  '2025-05-01 09:00:00', '2025-05-03 09:00:00', '2025-05-03 08:40:00', 'Torino',  'Milano',   7,  1, 5, 'COMPLETED', 'Auto in ottime condizioni.', CURRENT_TIMESTAMP),
    (9,  '2025-05-05 10:00:00', '2025-05-07 10:00:00', '2025-05-07 09:55:00', 'Milano',  'Bergamo',  8,  2, 4, 'COMPLETED', 'Freni leggermente rumorosi.', CURRENT_TIMESTAMP),
    (10, '2025-05-08 08:30:00', '2025-05-10 08:30:00', '2025-05-10 08:00:00', 'Roma',    'Firenze',  9,  3, 3, 'COMPLETED', 'AC non al top.', CURRENT_TIMESTAMP),
    (11, '2025-05-12 13:00:00', '2025-05-14 13:00:00', '2025-05-14 12:45:00', 'Bologna', 'Modena',   10, 4, 5, 'COMPLETED', 'Perfetta, nessun problema.', CURRENT_TIMESTAMP),
    (12, '2025-05-15 16:00:00', '2025-05-17 16:00:00', '2025-05-17 15:20:00', 'Genova',  'Torino',   11, 5, 4, 'COMPLETED', 'Interni puliti, esterni ok.', CURRENT_TIMESTAMP),
    (13, '2025-05-18 11:15:00', '2025-05-20 11:15:00', '2025-05-20 11:00:00', 'Verona',  'Vicenza',  12, 6, 4, 'COMPLETED', 'Buona tenuta di strada.', CURRENT_TIMESTAMP),
    (14, '2025-05-20 09:45:00', '2025-05-22 18:00:00', '2025-05-22 17:10:00', 'Padova',  'Venezia',  13, 7, 5, 'COMPLETED', 'Confort elevato.', CURRENT_TIMESTAMP),
    (15, '2025-05-23 07:30:00', '2025-05-25 07:30:00', '2025-05-25 07:20:00', 'Trieste', 'Udine',    14, 8, 3, 'COMPLETED', 'Consumi più alti del previsto.', CURRENT_TIMESTAMP),
    (16, '2025-05-26 12:00:00', '2025-05-28 12:00:00', '2025-05-28 11:40:00', 'Parma',   'Reggio Emilia', 15, 9, 4, 'COMPLETED', 'Molto silenziosa.', CURRENT_TIMESTAMP),
    (17, '2025-05-29 15:30:00', '2025-05-31 15:30:00', '2025-05-31 15:05:00', 'Pisa',    'Livorno',  16, 10, 5, 'COMPLETED', 'Esperienza top.', CURRENT_TIMESTAMP),
    (18, '2025-06-02 10:00:00', '2025-06-04 10:00:00', '2025-06-04 09:35:00', 'Perugia', 'Arezzo',   17, 11, 4, 'COMPLETED', 'Pulita e confortevole.', CURRENT_TIMESTAMP),
    (19, '2025-06-05 09:00:00', '2025-06-07 20:00:00', '2025-06-07 19:30:00', 'Como',    'Lecco',    18, 1,  5, 'COMPLETED', 'Tutto perfetto.', CURRENT_TIMESTAMP),
    (20, '2025-06-08 14:00:00', '2025-06-10 14:00:00', '2025-06-10 13:40:00', 'Lecce',   'Bari',     19, 2,  4, 'COMPLETED', 'Buona, solo piccoli rumori.', CURRENT_TIMESTAMP),
    (21, '2025-06-11 08:30:00', '2025-06-13 08:30:00', '2025-06-13 08:10:00', 'Cagliari','Sassari',  20, 3,  4, 'COMPLETED', 'Aria fresca ok.', CURRENT_TIMESTAMP),
    (22, '2025-06-14 18:00:00', '2025-06-16 18:00:00', '2025-06-16 17:55:00', 'Messina', 'Catania',  21, 4,  5, 'COMPLETED', 'Auto sportiva e stabile.', CURRENT_TIMESTAMP);
