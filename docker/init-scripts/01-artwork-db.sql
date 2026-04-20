-- artwork_db schema
-- Owned by Artwork Service (port 8081)

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE artists (
    id            UUID PRIMARY KEY,
    name          VARCHAR(200) NOT NULL,
    birth_date    DATE,
    birth_place   VARCHAR(150),
    nationality   VARCHAR(100),
    biography     TEXT,
    photo         BYTEA,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_artists_name ON artists (LOWER(name));

CREATE TABLE artworks (
    id              UUID PRIMARY KEY,
    title           VARCHAR(300) NOT NULL,
    year            INTEGER,
    description     TEXT,
    artist_id       UUID NOT NULL REFERENCES artists(id) ON DELETE RESTRICT,
    type            VARCHAR(50) NOT NULL,
    price_amount    NUMERIC(12, 2) NOT NULL,
    price_currency  VARCHAR(3) NOT NULL DEFAULT 'RON',
    status          VARCHAR(30) NOT NULL DEFAULT 'ON_DISPLAY',
    gallery_section VARCHAR(100),
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT valid_artwork_type CHECK (type IN (
        'PAINTING', 'SCULPTURE', 'DRAWING', 'PHOTOGRAPHY', 'PRINT', 'OTHER')),
    CONSTRAINT valid_artwork_status CHECK (status IN (
        'ON_DISPLAY', 'SOLD', 'IN_STORAGE', 'RESERVED'))
);

CREATE INDEX idx_artworks_artist_id ON artworks (artist_id);
CREATE INDEX idx_artworks_type      ON artworks (type);
CREATE INDEX idx_artworks_status    ON artworks (status);
CREATE INDEX idx_artworks_title     ON artworks (LOWER(title));

CREATE TABLE artwork_images (
    id            UUID PRIMARY KEY,
    artwork_id    UUID NOT NULL REFERENCES artworks(id) ON DELETE CASCADE,
    image_data    BYTEA NOT NULL,
    content_type  VARCHAR(50) NOT NULL,
    display_order INTEGER NOT NULL,
    CONSTRAINT max_3_images CHECK (display_order BETWEEN 1 AND 3),
    CONSTRAINT uq_artwork_image_order UNIQUE (artwork_id, display_order)
);

CREATE INDEX idx_artwork_images_artwork_id ON artwork_images (artwork_id);

CREATE TABLE sales (
    id                  UUID PRIMARY KEY,
    artwork_id          UUID NOT NULL REFERENCES artworks(id) ON DELETE RESTRICT,
    artwork_title       VARCHAR(300) NOT NULL,
    sold_by_user_id     UUID NOT NULL,
    sale_date           TIMESTAMP NOT NULL,
    sale_price_amount   NUMERIC(12, 2) NOT NULL,
    sale_price_currency VARCHAR(3) NOT NULL
);

CREATE INDEX idx_sales_artwork_id      ON sales (artwork_id);
CREATE INDEX idx_sales_sold_by_user_id ON sales (sold_by_user_id);
CREATE INDEX idx_sales_sale_date       ON sales (sale_date);

-- Auto-update updated_at timestamp
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_artists_updated_at
    BEFORE UPDATE ON artists
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_artworks_updated_at
    BEFORE UPDATE ON artworks
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
