-- =====================================================================
-- Hotel Reservation System - MySQL schema + sample data
-- Requires MySQL 8.0.16+ (CHECK constraints are enforced from that version)
-- Run:  mysql -u root -p < hotel_reservation.sql
-- =====================================================================

DROP DATABASE IF EXISTS hotel_reservation;
CREATE DATABASE hotel_reservation CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hotel_reservation;

-- users: one table for all roles (User -> Guest / Receptionist / Administrator)
CREATE TABLE users (
    user_id   INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(100) NOT NULL,
    role      ENUM('GUEST','RECEPTIONIST','ADMINISTRATOR') NOT NULL
) ENGINE=InnoDB;

-- rooms: room_number is UNIQUE (not the key) so the administrator can change a room number
-- without breaking the reservations that point to the room.
-- available = FALSE while the room has a CONFIRMED or CHECKED_IN reservation.
CREATE TABLE rooms (
    room_id       INT AUTO_INCREMENT PRIMARY KEY,
    room_number   INT NOT NULL UNIQUE,
    nightly_rate  DECIMAL(10,2) NOT NULL,
    available     BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_room_number  CHECK (room_number > 0),
    CONSTRAINT chk_nightly_rate CHECK (nightly_rate > 0)
) ENGINE=InnoDB;

-- reservations
--  reservation_id = Reservation.reservationNumber in the Java code (the program generates it).
--  status (same values as Reservation.Status):
--     REQUESTED -> CONFIRMED -> CHECKED_IN -> COMPLETED (check-out)
--     REQUESTED -> CANCELLED
--  checked_in_at / checked_out_at store the check-in and check-out times.
--  active_room: generated column = room_id only while the reservation is CONFIRMED or CHECKED_IN.
--  Its UNIQUE index guarantees "each room may have only one active confirmed reservation at a time"
--  (NULLs are ignored by UNIQUE).
CREATE TABLE reservations (
    reservation_id  INT PRIMARY KEY,
    guest_id        INT  NOT NULL,
    room_id         INT  NOT NULL,
    check_in        DATE NOT NULL,
    check_out       DATE NOT NULL,
    status          ENUM('REQUESTED','CONFIRMED','CHECKED_IN','COMPLETED','CANCELLED')
                    NOT NULL DEFAULT 'REQUESTED',
    checked_in_at   DATETIME NULL,
    checked_out_at  DATETIME NULL,
    active_room     INT GENERATED ALWAYS AS
                    (CASE WHEN status IN ('CONFIRMED','CHECKED_IN') THEN room_id ELSE NULL END) STORED,
    CONSTRAINT fk_res_guest FOREIGN KEY (guest_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_res_room  FOREIGN KEY (room_id)  REFERENCES rooms(room_id),
    CONSTRAINT chk_dates CHECK (check_out > check_in),
    CONSTRAINT uq_one_active_per_room UNIQUE (active_room)
) ENGINE=InnoDB;

CREATE INDEX idx_res_guest  ON reservations(guest_id);
CREATE INDEX idx_res_status ON reservations(status);

-- =====================================================================
-- Sample data
-- =====================================================================
INSERT INTO users (username, password, role) VALUES
 ('admin',      'admin123', 'ADMINISTRATOR'),
 ('reception1', 'rec123',   'RECEPTIONIST'),
 ('sara',       'sara123',  'GUEST'),
 ('noura',      'noura123', 'GUEST'),
 ('lama',       'lama123',  'GUEST');

INSERT INTO rooms (room_number, nightly_rate, available) VALUES
 (101, 250.00, TRUE),
 (102, 250.00, FALSE),   -- CONFIRMED reservation (waiting for check-in)
 (103, 300.00, FALSE),   -- guest already CHECKED_IN
 (201, 400.00, TRUE),
 (202, 400.00, TRUE),
 (301, 650.00, TRUE);

INSERT INTO reservations (reservation_id, guest_id, room_id, check_in, check_out, status, checked_in_at, checked_out_at) VALUES
 (1, (SELECT user_id FROM users WHERE username='sara'),  (SELECT room_id FROM rooms WHERE room_number=101), '2026-11-25', '2026-11-28', 'REQUESTED',  NULL, NULL),
 (2, (SELECT user_id FROM users WHERE username='noura'), (SELECT room_id FROM rooms WHERE room_number=102), '2026-11-20', '2026-11-23', 'CONFIRMED',  NULL, NULL),
 (3, (SELECT user_id FROM users WHERE username='lama'),  (SELECT room_id FROM rooms WHERE room_number=103), '2026-11-14', '2026-11-18', 'CHECKED_IN', '2026-11-14 14:05:00', NULL),
 (4, (SELECT user_id FROM users WHERE username='sara'),  (SELECT room_id FROM rooms WHERE room_number=201), '2026-10-01', '2026-10-04', 'COMPLETED',  '2026-10-01 13:30:00', '2026-10-04 11:00:00'),
 (5, (SELECT user_id FROM users WHERE username='noura'), (SELECT room_id FROM rooms WHERE room_number=202), '2026-10-10', '2026-10-12', 'CANCELLED',  NULL, NULL);
