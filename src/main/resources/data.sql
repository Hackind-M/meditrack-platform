INSERT INTO patients (id, full_name, date_of_birth, phone, gender) VALUES
    ('11111111-1111-1111-1111-111111111111', 'Selamawit Bekele', '1998-04-12', '+251911000001', 'Female'),
    ('22222222-2222-2222-2222-222222222222', 'Dawit Tadesse', '1992-09-23', '+251911000002', 'Male');

INSERT INTO doctors (id, full_name, specialization, license_number) VALUES
    ('33333333-3333-3333-3333-333333333333', 'Dr. Hana Girma', 'Internal Medicine', 'LIC-ET-1042'),
    ('44444444-4444-4444-4444-444444444444', 'Dr. Samuel Kebede', 'Cardiology', 'LIC-ET-2088');

INSERT INTO appointments (id, patient_id, doctor_id, slot_time, priority, queue_position, status) VALUES
    ('55555555-5555-5555-5555-555555555555',
     '11111111-1111-1111-1111-111111111111',
     '33333333-3333-3333-3333-333333333333',
     CURRENT_TIMESTAMP,
     'NORMAL',
     1,
     'WAITING');
