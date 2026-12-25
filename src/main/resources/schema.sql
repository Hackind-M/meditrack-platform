CREATE TABLE IF NOT EXISTS patients (
    id UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    date_of_birth DATE NOT NULL,
    phone VARCHAR(64) NOT NULL,
    gender VARCHAR(32) NOT NULL
);

CREATE TABLE IF NOT EXISTS doctors (
    id UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    specialization VARCHAR(128) NOT NULL,
    license_number VARCHAR(128) NOT NULL
);

CREATE TABLE IF NOT EXISTS appointments (
    id UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    patient_id UUID NOT NULL REFERENCES patients(id),
    doctor_id UUID NOT NULL REFERENCES doctors(id),
    slot_time TIMESTAMP WITH TIME ZONE NOT NULL,
    priority VARCHAR(32) NOT NULL,
    queue_position INT NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'WAITING'
);

CREATE TABLE IF NOT EXISTS triage_vitals (
    id UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    appointment_id UUID NOT NULL REFERENCES appointments(id),
    blood_pressure VARCHAR(32) NOT NULL,
    temperature_c DECIMAL(4,1) NOT NULL,
    pulse_bpm INT NOT NULL,
    spo2 INT NOT NULL,
    allergies VARCHAR(500) NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS medical_records (
    id UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    patient_id UUID NOT NULL REFERENCES patients(id),
    subjective TEXT NOT NULL,
    objective TEXT NOT NULL,
    assessment TEXT NOT NULL,
    plan TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS record_addenda (
    id UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    record_id UUID NOT NULL REFERENCES medical_records(id),
    note TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS lab_orders (
    id UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    patient_id UUID NOT NULL REFERENCES patients(id),
    test_name VARCHAR(255) NOT NULL
);
