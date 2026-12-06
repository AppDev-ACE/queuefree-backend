-- ── Places ────────────────────────────────────────────────────────────────────

INSERT INTO places (id, name, address, category, lat, lng, opens_at, closes_at, crowd_status) VALUES
  ('a1000000-0000-0000-0000-000000000001', 'City Care Clinic',         '12, Lake View Road, Anna Nagar',         'CLINIC', 13.0850, 80.2101, '09:00', '18:00', 'MODERATE'),
  ('a1000000-0000-0000-0000-000000000002', 'Union Bank, Anna Nagar',   '45, Peters Road, Anna Nagar',            'BANK',   13.0891, 80.2155, '10:00', '16:00', 'BUSY'),
  ('a1000000-0000-0000-0000-000000000003', 'Regional Transport Office','RTO Complex, Guindy',                    'GOVT',   13.0067, 80.2206, '09:30', '17:00', 'QUIET'),
  ('a1000000-0000-0000-0000-000000000004', 'Health Centre, Adyar',     '7, 4th Cross Street, Adyar',             'CLINIC', 13.0012, 80.2565, '09:00', '19:00', 'QUIET'),
  ('a1000000-0000-0000-0000-000000000005', 'State Bank, T Nagar',      '23, Usman Road, T Nagar',                'BANK',   13.0418, 80.2341, '10:00', '16:00', 'MODERATE'),
  ('a1000000-0000-0000-0000-000000000006', 'Passport Seva Kendra',     'CMDA Tower, Koyambedu',                  'GOVT',   13.0694, 80.1948, '09:00', '17:00', 'BUSY');

INSERT INTO place_services (id, place_id, name, duration_mins) VALUES
  ('b1000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'General Consultation', 15),
  ('b1000000-0000-0000-0000-000000000002', 'a1000000-0000-0000-0000-000000000001', 'Lab Tests',            10),
  ('b1000000-0000-0000-0000-000000000003', 'a1000000-0000-0000-0000-000000000001', 'Vaccination',          10),
  ('b1000000-0000-0000-0000-000000000004', 'a1000000-0000-0000-0000-000000000002', 'Account Services',     20),
  ('b1000000-0000-0000-0000-000000000005', 'a1000000-0000-0000-0000-000000000002', 'Loan Enquiry',         30),
  ('b1000000-0000-0000-0000-000000000006', 'a1000000-0000-0000-0000-000000000002', 'Fixed Deposit',        20),
  ('b1000000-0000-0000-0000-000000000007', 'a1000000-0000-0000-0000-000000000003', 'Driving Licence',      30),
  ('b1000000-0000-0000-0000-000000000008', 'a1000000-0000-0000-0000-000000000003', 'Vehicle Registration', 25),
  ('b1000000-0000-0000-0000-000000000009', 'a1000000-0000-0000-0000-000000000003', 'NOC Certificate',      20),
  ('b1000000-0000-0000-0000-000000000010', 'a1000000-0000-0000-0000-000000000004', 'General Consultation', 15),
  ('b1000000-0000-0000-0000-000000000011', 'a1000000-0000-0000-0000-000000000004', 'Dental Care',          20),
  ('b1000000-0000-0000-0000-000000000012', 'a1000000-0000-0000-0000-000000000004', 'Eye Checkup',          15),
  ('b1000000-0000-0000-0000-000000000013', 'a1000000-0000-0000-0000-000000000005', 'Account Services',     20),
  ('b1000000-0000-0000-0000-000000000014', 'a1000000-0000-0000-0000-000000000005', 'Cheque Deposit',       10),
  ('b1000000-0000-0000-0000-000000000015', 'a1000000-0000-0000-0000-000000000005', 'Loan Enquiry',         30),
  ('b1000000-0000-0000-0000-000000000016', 'a1000000-0000-0000-0000-000000000006', 'Fresh Passport',       45),
  ('b1000000-0000-0000-0000-000000000017', 'a1000000-0000-0000-0000-000000000006', 'Passport Renewal',     30),
  ('b1000000-0000-0000-0000-000000000018', 'a1000000-0000-0000-0000-000000000006', 'Tatkal Passport',      30);

INSERT INTO slots (place_service_id, slot_date, start_time, end_time, capacity, booked_count)
SELECT 'b1000000-0000-0000-0000-000000000001', CURRENT_DATE + d, t::time, (t::time + INTERVAL '30 minutes'), 8, floor(random() * 8)::int
FROM generate_series(0, 4) AS d, unnest(ARRAY['10:00','10:30','11:00','11:30','12:00','12:30','14:00','14:30','15:00','15:30','16:00','16:30']) AS t;

INSERT INTO slots (place_service_id, slot_date, start_time, end_time, capacity, booked_count)
SELECT 'b1000000-0000-0000-0000-000000000004', CURRENT_DATE + d, t::time, (t::time + INTERVAL '30 minutes'), 6, floor(random() * 6)::int
FROM generate_series(0, 4) AS d, unnest(ARRAY['10:00','10:30','11:00','11:30','12:00','14:00','14:30','15:00','15:30']) AS t;

INSERT INTO slots (place_service_id, slot_date, start_time, end_time, capacity, booked_count)
SELECT 'b1000000-0000-0000-0000-000000000007', CURRENT_DATE + d, t::time, (t::time + INTERVAL '30 minutes'), 5, floor(random() * 5)::int
FROM generate_series(0, 4) AS d, unnest(ARRAY['09:30','10:00','10:30','11:00','11:30','14:00','14:30','15:00','15:30','16:00']) AS t;

INSERT INTO slots (place_service_id, slot_date, start_time, end_time, capacity, booked_count)
SELECT 'b1000000-0000-0000-0000-000000000016', CURRENT_DATE + d, t::time, (t::time + INTERVAL '45 minutes'), 4, floor(random() * 4)::int
FROM generate_series(0, 4) AS d, unnest(ARRAY['09:00','10:00','11:00','12:00','14:00','15:00','16:00']) AS t;

INSERT INTO slots (place_service_id, slot_date, start_time, end_time, capacity, booked_count)
SELECT 'b1000000-0000-0000-0000-000000000010', CURRENT_DATE + d, t::time, (t::time + INTERVAL '15 minutes'), 10, floor(random() * 10)::int
FROM generate_series(0, 4) AS d, unnest(ARRAY['09:00','09:15','09:30','09:45','10:00','10:15','10:30','10:45','11:00','11:15','11:30','11:45','14:00','14:15','14:30','14:45','15:00','15:15','15:30','15:45','16:00','16:15','16:30','16:45']) AS t;
