-- =====================================================
-- MediAI Care - Complete Database Schema + Sample Data
-- =====================================================

CREATE DATABASE IF NOT EXISTS mediai_care_db;
USE mediai_care_db;

-- ── USERS TABLE ─────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20) UNIQUE,
    role ENUM('PATIENT', 'DOCTOR', 'ADMIN') DEFAULT 'PATIENT',
    gender VARCHAR(20),
    date_of_birth VARCHAR(20),
    address VARCHAR(500),
    city VARCHAR(100),
    profile_image VARCHAR(500),
    otp VARCHAR(10),
    is_verified BOOLEAN DEFAULT true,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role)
);

-- ── DOCTORS TABLE ────────────────────────────────────
CREATE TABLE IF NOT EXISTS doctors (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    qualification VARCHAR(500),
    experience VARCHAR(100),
    phone VARCHAR(20),
    profile_image VARCHAR(500),
    bio TEXT,
    license_number VARCHAR(50),
    rating DECIMAL(3,2) DEFAULT 4.5,
    total_reviews INT DEFAULT 0,
    consultation_fee INT DEFAULT 500,
    is_available BOOLEAN DEFAULT true,
    is_approved BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true,
    start_time VARCHAR(10) DEFAULT '09:00',
    end_time VARCHAR(10) DEFAULT '17:00',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_specialization (specialization),
    INDEX idx_is_approved (is_approved)
);

-- ── DOCTOR AVAILABLE DAYS ────────────────────────────
CREATE TABLE IF NOT EXISTS doctor_available_days (
    doctor_id BIGINT NOT NULL,
    day VARCHAR(20),
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
);

-- ── APPOINTMENTS TABLE ───────────────────────────────
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    appointment_date DATE NOT NULL,
    time_slot VARCHAR(20) NOT NULL,
    status ENUM('SCHEDULED','CONFIRMED','COMPLETED','CANCELLED','NO_SHOW') DEFAULT 'SCHEDULED',
    symptoms TEXT,
    notes VARCHAR(500),
    consultation_fee INT,
    meeting_link VARCHAR(500),
    is_online BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE,
    INDEX idx_patient (patient_id),
    INDEX idx_doctor (doctor_id),
    INDEX idx_date (appointment_date),
    INDEX idx_status (status)
);

-- ── PRESCRIPTIONS TABLE ──────────────────────────────
CREATE TABLE IF NOT EXISTS prescriptions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    appointment_id BIGINT UNIQUE NOT NULL,
    diagnosis TEXT,
    instructions TEXT,
    follow_up_date DATE,
    lab_tests VARCHAR(500),
    diet_advice TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE CASCADE
);

-- ── PRESCRIPTION MEDICINES ───────────────────────────
CREATE TABLE IF NOT EXISTS prescription_medicines (
    prescription_id BIGINT NOT NULL,
    name VARCHAR(200),
    dosage VARCHAR(100),
    frequency VARCHAR(100),
    duration VARCHAR(100),
    instructions VARCHAR(500),
    FOREIGN KEY (prescription_id) REFERENCES prescriptions(id) ON DELETE CASCADE
);

-- ── CHATBOT HISTORY ──────────────────────────────────
CREATE TABLE IF NOT EXISTS chatbot_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    message TEXT NOT NULL,
    response TEXT,
    message_type ENUM('GENERAL','SYMPTOM_CHECK','MEDICINE_INFO','APPOINTMENT','EMERGENCY') DEFAULT 'GENERAL',
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_user (user_id)
);

-- =====================================================
-- SAMPLE DATA
-- =====================================================

-- Admin user (password: admin123)
INSERT INTO users (name, email, password, phone, role, gender, is_verified, is_active) VALUES
('Admin User', 'admin@mediaicare.com', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '9000000001', 'ADMIN', 'Male', true, true);

-- Patient users (password: demo1234)
INSERT INTO users (name, email, password, phone, role, gender, date_of_birth, city, is_verified, is_active) VALUES
('Amit Sharma', 'patient@demo.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '9876543201', 'PATIENT', 'Male', '1990-05-15', 'Delhi', true, true),
('Neha Patel', 'neha@demo.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '9876543202', 'PATIENT', 'Female', '1992-08-20', 'Mumbai', true, true),
('Rahul Kumar', 'rahul@demo.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '9876543203', 'PATIENT', 'Male', '1988-03-10', 'Bangalore', true, true);

-- Sample doctors (password: demo1234)
INSERT INTO doctors (name, email, password, specialization, qualification, experience, phone, rating, total_reviews, consultation_fee, is_available, is_approved, bio) VALUES
('Dr. Rajesh Verma',   'doctor@demo.com',   '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Cardiology',       'MBBS, MD Cardiology, FACC',    '15 years', '9876500001', 4.9, 128, 800,  true, true, 'Senior Cardiologist with 15+ years treating heart conditions.'),
('Dr. Priya Singh',    'priya@demo.com',    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Dermatology',      'MBBS, MD Dermatology',         '10 years', '9876500002', 4.8, 96,  600,  true, true, 'Expert Dermatologist specializing in skin disorders.'),
('Dr. Arjun Nair',     'arjun@demo.com',    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Neurology',        'MBBS, MD, DM Neurology',       '12 years', '9876500003', 4.7, 74,  900,  true, true, 'Neurologist specializing in brain and nervous system.'),
('Dr. Ananya Mehta',   'ananya@demo.com',   '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Pediatrics',       'MBBS, MD Pediatrics',          '8 years',  '9876500004', 4.9, 112, 500,  true, true, 'Caring pediatrician dedicated to children health.'),
('Dr. Vikram Shah',    'vikram@demo.com',   '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Orthopedics',      'MBBS, MS Orthopedics',         '14 years', '9876500005', 4.8, 87,  700,  true, true, 'Orthopedic surgeon specializing in joint and bone.'),
('Dr. Sunita Rao',     'sunita@demo.com',   '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Gynecology',       'MBBS, MS Gynecology',          '11 years', '9876500006', 4.9, 145, 700,  true, true, 'Experienced Gynecologist and women health specialist.'),
('Dr. Kiran Desai',    'kiran@demo.com',    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'General Physician', 'MBBS, MD General Medicine',   '9 years',  '9876500007', 4.6, 65,  400,  true, true, 'General physician for all primary health concerns.'),
('Dr. Rohit Gupta',    'rohit@demo.com',    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Psychiatry',       'MBBS, MD Psychiatry',          '13 years', '9876500008', 4.7, 58,  800,  true, false, 'Psychiatrist specializing in mental health (pending approval).');

-- Doctor available days
INSERT INTO doctor_available_days (doctor_id, day) VALUES
(1,'Monday'),(1,'Wednesday'),(1,'Friday'),
(2,'Tuesday'),(2,'Thursday'),(2,'Saturday'),
(3,'Monday'),(3,'Wednesday'),(3,'Friday'),
(4,'Monday'),(4,'Tuesday'),(4,'Wednesday'),(4,'Thursday'),(4,'Friday'),
(5,'Tuesday'),(5,'Thursday'),
(6,'Monday'),(6,'Wednesday'),(6,'Friday'),
(7,'Monday'),(7,'Tuesday'),(7,'Wednesday'),(7,'Thursday'),(7,'Friday'),(7,'Saturday');

-- Sample appointments
INSERT INTO appointments (patient_id, doctor_id, appointment_date, time_slot, status, symptoms, consultation_fee, is_online) VALUES
(2, 1, CURDATE() + INTERVAL 2 DAY,  '10:00 AM', 'SCHEDULED',  'Chest pain and shortness of breath',     800, false),
(2, 7, CURDATE() - INTERVAL 5 DAY,  '11:30 AM', 'COMPLETED',  'Fever, cough and headache',              400, false),
(3, 2, CURDATE() + INTERVAL 1 DAY,  '02:00 PM', 'CONFIRMED',  'Skin rash and itching on hands',         600, false),
(4, 3, CURDATE() - INTERVAL 10 DAY, '09:00 AM', 'COMPLETED',  'Frequent headaches and dizziness',       900, true),
(2, 4, CURDATE() + INTERVAL 3 DAY,  '03:30 PM', 'SCHEDULED',  'Child vaccination and routine checkup',  500, false),
(3, 5, CURDATE() - INTERVAL 2 DAY,  '10:30 AM', 'CANCELLED',  'Knee pain and swelling',                 700, false);

-- Sample prescriptions for completed appointments
INSERT INTO prescriptions (appointment_id, diagnosis, instructions, follow_up_date, diet_advice) VALUES
(2, 'Viral Upper Respiratory Tract Infection', 'Take complete rest for 3 days. Drink plenty of fluids. Avoid cold drinks and oily food.', CURDATE() + INTERVAL 7 DAY, 'Eat light food like khichdi, soup. Drink warm water with honey.'),
(4, 'Tension Headache with mild vertigo', 'Avoid bright screens before sleep. Practice relaxation techniques. Maintain regular sleep schedule.', CURDATE() + INTERVAL 14 DAY, 'Reduce caffeine intake. Stay well hydrated.');

INSERT INTO prescription_medicines (prescription_id, name, dosage, frequency, duration, instructions) VALUES
(1, 'Paracetamol 500mg', '1 tablet', 'Twice daily', '5 days', 'Take after food'),
(1, 'Cetirizine 10mg', '1 tablet', 'Once daily at night', '5 days', 'May cause drowsiness'),
(1, 'Vitamin C 500mg', '1 tablet', 'Once daily', '7 days', 'Take with meals'),
(2, 'Flunarizine 5mg', '1 tablet', 'Once daily at bedtime', '30 days', 'Do not stop suddenly'),
(2, 'Ibuprofen 400mg', '1 tablet', 'Twice daily', '5 days', 'Take only when pain occurs, after food');

-- =====================================================
-- INDEXES FOR PERFORMANCE
-- =====================================================

CREATE INDEX idx_apt_date_status ON appointments(appointment_date, status);
CREATE INDEX idx_chat_user_time ON chatbot_history(user_id, timestamp);

-- =====================================================
-- VERIFY SETUP
-- =====================================================
SELECT 'Database setup complete!' AS status;
SHOW TABLES;
SELECT 'Users created:' AS info, COUNT(*) AS count FROM users;
SELECT 'Doctors created:' AS info, COUNT(*) AS count FROM doctors;
SELECT 'Appointments created:' AS info, COUNT(*) AS count FROM appointments;
