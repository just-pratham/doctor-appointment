INSERT INTO doctors (id, name, specialization, experience)
VALUES
    ('10000000-0000-0000-0000-000000000001', 'John Smith', 'Cardiologist', 12),
    ('10000000-0000-0000-0000-000000000002', 'Sarah Johnson', 'Dermatologist', 8),
    ('10000000-0000-0000-0000-000000000003', 'Michael Brown', 'Dentist', 10)
ON CONFLICT (id) DO NOTHING;

INSERT INTO users (id, name, email, password, role)
VALUES (
    '20000000-0000-0000-0000-000000000001',
    'Demo Patient',
    'patient@test.com',
    NULL,
    'PATIENT'
)
ON CONFLICT (email) DO NOTHING;
