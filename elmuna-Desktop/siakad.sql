-- 1. Tabel Biodata Guru
CREATE TABLE guru (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nip VARCHAR(30) UNIQUE,                  -- boleh NULL jika guru honorer/belum punya NIP
    nama_lengkap VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    no_hp VARCHAR(20),
    jenis_kelamin ENUM('L', 'P') NOT NULL,
    bidang_studi VARCHAR(100),               -- contoh: Matematika, Bahasa Indonesia
    status_aktif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. Tabel Akun Login & Role (Satu Pintu untuk TU, Guru, Siswa)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,    -- contoh: admin.tu / NIP guru / NIS siswa
    password_hash VARCHAR(255) NOT NULL,     -- wajib hash BCrypt, jangan teks polos
    role ENUM('ADMIN_TU', 'GURU', 'SISWA') NOT NULL,
    guru_id BIGINT NULL UNIQUE,              -- terisi hanya jika role = GURU
    siswa_id BIGINT NULL UNIQUE,             -- terisi hanya jika role = SISWA (sesuaikan dgn PK tabel siswa)
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_login TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_users_guru FOREIGN KEY (guru_id) REFERENCES guru(id) ON DELETE SET NULL,
    CONSTRAINT fk_users_siswa FOREIGN KEY (siswa_id) REFERENCES siswa(id) ON DELETE SET NULL
);
