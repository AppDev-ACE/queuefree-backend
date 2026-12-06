-- Enable UUID generation
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ── Users ────────────────────────────────────────────────────────────────────
CREATE TABLE users (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    firebase_uid VARCHAR(128) UNIQUE NOT NULL,
    name         VARCHAR(100),
    phone        VARCHAR(20),
    created_at   TIMESTAMP NOT NULL DEFAULT now()
);

-- ── Places ───────────────────────────────────────────────────────────────────
CREATE TYPE place_category AS ENUM ('CLINIC', 'BANK', 'GOVT', 'OTHER');
CREATE TYPE crowd_status   AS ENUM ('QUIET', 'MODERATE', 'BUSY');

CREATE TABLE places (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(200) NOT NULL,
    address       VARCHAR(500),
    category      place_category NOT NULL DEFAULT 'OTHER',
    lat           DECIMAL(9,6),
    lng           DECIMAL(9,6),
    opens_at      TIME,
    closes_at     TIME,
    crowd_status  crowd_status NOT NULL DEFAULT 'QUIET',
    created_at    TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_places_category ON places(category);
CREATE INDEX idx_places_location ON places(lat, lng);

-- ── Place Services ────────────────────────────────────────────────────────────
CREATE TABLE place_services (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    place_id       UUID NOT NULL REFERENCES places(id) ON DELETE CASCADE,
    name           VARCHAR(200) NOT NULL,
    duration_mins  INT NOT NULL DEFAULT 15,
    created_at     TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_place_services_place ON place_services(place_id);

-- ── Slots ─────────────────────────────────────────────────────────────────────
CREATE TABLE slots (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    place_service_id  UUID NOT NULL REFERENCES place_services(id) ON DELETE CASCADE,
    slot_date         DATE NOT NULL,
    start_time        TIME NOT NULL,
    end_time          TIME NOT NULL,
    capacity          INT NOT NULL,
    booked_count      INT NOT NULL DEFAULT 0,
    created_at        TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT chk_booked_count CHECK (booked_count >= 0 AND booked_count <= capacity)
);

CREATE INDEX idx_slots_service_date ON slots(place_service_id, slot_date);

-- ── Bookings ──────────────────────────────────────────────────────────────────
CREATE TYPE booking_status AS ENUM ('CONFIRMED', 'CANCELLED', 'COMPLETED', 'NO_SHOW');

CREATE TABLE bookings (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id            UUID NOT NULL REFERENCES users(id),
    slot_id            UUID NOT NULL REFERENCES slots(id),
    status             booking_status NOT NULL DEFAULT 'CONFIRMED',
    cancel_free_until  TIMESTAMP NOT NULL,
    created_at         TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_bookings_user   ON bookings(user_id);
CREATE INDEX idx_bookings_slot   ON bookings(slot_id);
CREATE INDEX idx_bookings_status ON bookings(status);

-- ── Tokens ────────────────────────────────────────────────────────────────────
CREATE TABLE tokens (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id      UUID UNIQUE NOT NULL REFERENCES bookings(id),
    token_number    VARCHAR(10) NOT NULL,
    queue_position  INT,
    checked_in      BOOLEAN NOT NULL DEFAULT false,
    checked_in_at   TIMESTAMP,
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_tokens_booking ON tokens(booking_id);
