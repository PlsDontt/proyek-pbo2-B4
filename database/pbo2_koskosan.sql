-- Skrip database Aplikasi Pengelolaan Kos-kosan (Kelompok B4)
-- Jalankan seluruh skrip di HeidiSQL. Skrip menghapus lalu membuat ulang database,
-- sehingga dapat dijalankan kapan saja untuk mengembalikan data contoh.

DROP DATABASE IF EXISTS pbo2_koskosan;
CREATE DATABASE pbo2_koskosan CHARACTER SET utf8mb4;
USE pbo2_koskosan;

CREATE TABLE pengguna (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    kata_sandi_hash VARCHAR(255) NOT NULL,
    peran           ENUM('PEMILIK', 'PETUGAS') NOT NULL
);

CREATE TABLE kamar (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nomor         VARCHAR(10) NOT NULL UNIQUE,
    tipe          ENUM('STANDAR', 'AC') NOT NULL,
    tarif_bulanan INT NOT NULL CHECK (tarif_bulanan > 0),
    status        ENUM('KOSONG', 'TERISI') NOT NULL DEFAULT 'KOSONG'
);

CREATE TABLE penghuni (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    nomor_hp      VARCHAR(20)  NOT NULL UNIQUE,
    asal          VARCHAR(100) NOT NULL,
    tanggal_masuk DATE         NOT NULL,
    kamar_id      INT NULL UNIQUE,
    FOREIGN KEY (kamar_id) REFERENCES kamar(id)
);

CREATE TABLE pembayaran (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    penghuni_id   INT     NOT NULL,
    kamar_id      INT     NOT NULL,
    bulan_tagihan CHAR(7) NOT NULL,
    tanggal_bayar DATE    NOT NULL,
    jumlah        INT     NOT NULL,
    status        ENUM('TEPAT_WAKTU', 'TERLAMBAT') NOT NULL,
    UNIQUE (penghuni_id, bulan_tagihan),
    FOREIGN KEY (penghuni_id) REFERENCES penghuni(id),
    FOREIGN KEY (kamar_id) REFERENCES kamar(id)
);

-- Akun contoh: pemilik / pemilik123 dan petugas / petugas123
INSERT INTO pengguna (username, kata_sandi_hash, peran) VALUES
    ('pemilik', SHA2('pemilik123', 256), 'PEMILIK'),
    ('petugas', SHA2('petugas123', 256), 'PETUGAS');

-- id kamar mengikuti urutan baris: 101 = 1, 102 = 2, dan seterusnya sampai 204 = 8
INSERT INTO kamar (nomor, tipe, tarif_bulanan, status) VALUES
    ('101', 'STANDAR', 500000, 'KOSONG'),
    ('102', 'STANDAR', 500000, 'TERISI'),
    ('103', 'AC',      800000, 'KOSONG'),
    ('104', 'STANDAR', 500000, 'TERISI'),
    ('201', 'AC',      800000, 'TERISI'),
    ('202', 'AC',      800000, 'KOSONG'),
    ('203', 'AC',      800000, 'TERISI'),
    ('204', 'STANDAR', 500000, 'KOSONG');

-- Kamar berstatus TERISI tepat sama dengan kamar yang dipakai penghuni di bawah ini
INSERT INTO penghuni (nama, nomor_hp, asal, tanggal_masuk, kamar_id) VALUES
    ('Andi Pratama',  '081234567801', 'Banjarmasin', '2026-08-01', 2),
    ('Siti Rahma',    '081234567802', 'Martapura',   '2026-09-15', 5),
    ('Budi Santoso',  '081234567803', 'Barabai',     '2026-11-01', NULL),
    ('Dewi Lestari',  '081234567804', 'Banjarbaru',  '2026-10-01', 7),
    ('Rizky Maulana', '081234567805', 'Kandangan',   '2026-10-15', 4);

-- Terlambat jika dibayar setelah tanggal 10 pada bulan tagihan: jumlah = tarif + denda 10000.
-- Rizky (id 5) sengaja belum punya pembayaran agar dapat dipakai untuk demo bayar dan hapus.
INSERT INTO pembayaran (penghuni_id, kamar_id, bulan_tagihan, tanggal_bayar, jumlah, status) VALUES
    (1, 2, '2026-08', '2026-08-05', 500000, 'TEPAT_WAKTU'),
    (1, 2, '2026-09', '2026-09-14', 510000, 'TERLAMBAT'),
    (1, 2, '2026-10', '2026-10-08', 500000, 'TEPAT_WAKTU'),
    (1, 2, '2026-11', '2026-11-05', 500000, 'TEPAT_WAKTU'),
    (1, 2, '2026-12', '2026-12-03', 500000, 'TEPAT_WAKTU'),
    (2, 5, '2026-10', '2026-10-09', 800000, 'TEPAT_WAKTU'),
    (2, 5, '2026-11', '2026-11-14', 810000, 'TERLAMBAT'),
    (2, 5, '2026-12', '2026-12-10', 800000, 'TEPAT_WAKTU'),
    (4, 7, '2026-10', '2026-10-06', 800000, 'TEPAT_WAKTU'),
    (4, 7, '2026-11', '2026-11-20', 810000, 'TERLAMBAT'),
    (4, 7, '2026-12', '2026-12-12', 810000, 'TERLAMBAT');
