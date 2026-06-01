CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO app_user (id, name, email, password, role)
VALUES
    (1, 'Mihai Contractor', 'contractor@forestapp.ro', crypt('Password123!', gen_salt('bf')), 'CONTRACTOR'),
    (2, 'Irina Ocol', 'ocol@forestapp.ro', crypt('Password123!', gen_salt('bf')), 'OCOL'),
    (3, 'Andrei Authority', 'authority@forestapp.ro', crypt('Password123!', gen_salt('bf')), 'AUTHORITY')
ON CONFLICT (email) DO NOTHING;

INSERT INTO forest (id, code, name, county, locality, area, protection_status, owner_id, responsible_ocol_id)
VALUES
    (1, 'RO-BV-001', 'Padurea Ciucas', 'Brasov', 'Sacele', 185.40, 'Managed production forest', 1, 2),
    (2, 'RO-CJ-008', 'Padurea Apuseni Est', 'Cluj', 'Huedin', 132.75, 'Mixed protection area', 1, 2)
ON CONFLICT (code) DO NOTHING;

INSERT INTO stand (id, forest_id, species, age, area, allowed_volume, intervention_type)
VALUES
    (1, 1, 'Molid', 65, 42.50, 320.00, 'Conservation thinning'),
    (2, 1, 'Brad', 55, 28.10, 190.00, 'Sanitation cut'),
    (3, 2, 'Fag', 80, 36.00, 240.00, 'Progressive regeneration')
ON CONFLICT DO NOTHING;

INSERT INTO cutting_request (id, forest_id, stand_id, requester_id, requested_volume, reason, status, submitted_at, updated_at, reviewer_notes)
VALUES
    (1, 1, 1, 1, 150.00, 'Selective thinning after pest stress observations.', 'SUBMITTED', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days', NULL),
    (2, 2, 3, 1, 110.00, 'Controlled extraction for trail corridor safety.', 'APPROVED', CURRENT_TIMESTAMP - INTERVAL '14 days', CURRENT_TIMESTAMP - INTERVAL '9 days', 'Volume adjusted after field review.'),
    (3, 1, 2, 1, 95.00, 'Storm damage recovery intervention.', 'MARKING_SCHEDULED', CURRENT_TIMESTAMP - INTERVAL '10 days', CURRENT_TIMESTAMP - INTERVAL '3 days', 'Marking required before final authorization.')
ON CONFLICT DO NOTHING;

INSERT INTO marking_visit (id, request_id, official_id, scheduled_at, status)
VALUES
    (1, 3, 2, CURRENT_TIMESTAMP + INTERVAL '4 days', 'SCHEDULED')
ON CONFLICT DO NOTHING;

INSERT INTO exploitation_lot (id, forest_id, contractor_id, approved_volume, start_date, deadline, status, source_type)
VALUES
    (1, 2, 1, 110.00, (CURRENT_DATE + INTERVAL '5 days')::date, (CURRENT_DATE + INTERVAL '70 days')::date, 'PLANNED', 'REQUEST_APPROVAL')
ON CONFLICT DO NOTHING;

INSERT INTO guard_contract (id, forest_id, ocol_id, start_date, end_date, responsible_engineer)
VALUES
    (1, 1, 2, (CURRENT_DATE - INTERVAL '3 months')::date, (CURRENT_DATE + INTERVAL '9 months')::date, 'ing. Ioan Muresan')
ON CONFLICT DO NOTHING;

INSERT INTO alert (id, forest_id, county, change_area, confidence, status, created_at)
VALUES
    (1, 1, 'Brasov', 4.20, 0.81, 'NEW', CURRENT_TIMESTAMP - INTERVAL '2 days'),
    (2, 2, 'Cluj', 2.80, 0.67, 'UNDER_ANALYSIS', CURRENT_TIMESTAMP - INTERVAL '6 days')
ON CONFLICT DO NOTHING;

INSERT INTO alert_settings (id, user_id, notifications_enabled, selected_counties)
VALUES
    (1, 3, TRUE, 'Brasov,Cluj')
ON CONFLICT (user_id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('app_user', 'id'), COALESCE((SELECT MAX(id) FROM app_user), 1), true);
SELECT setval(pg_get_serial_sequence('forest', 'id'), COALESCE((SELECT MAX(id) FROM forest), 1), true);
SELECT setval(pg_get_serial_sequence('stand', 'id'), COALESCE((SELECT MAX(id) FROM stand), 1), true);
SELECT setval(pg_get_serial_sequence('cutting_request', 'id'), COALESCE((SELECT MAX(id) FROM cutting_request), 1), true);
SELECT setval(pg_get_serial_sequence('marking_visit', 'id'), COALESCE((SELECT MAX(id) FROM marking_visit), 1), true);
SELECT setval(pg_get_serial_sequence('exploitation_lot', 'id'), COALESCE((SELECT MAX(id) FROM exploitation_lot), 1), true);
SELECT setval(pg_get_serial_sequence('guard_contract', 'id'), COALESCE((SELECT MAX(id) FROM guard_contract), 1), true);
SELECT setval(pg_get_serial_sequence('alert', 'id'), COALESCE((SELECT MAX(id) FROM alert), 1), true);
SELECT setval(pg_get_serial_sequence('alert_settings', 'id'), COALESCE((SELECT MAX(id) FROM alert_settings), 1), true);
