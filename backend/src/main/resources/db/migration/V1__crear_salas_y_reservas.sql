CREATE TABLE sala (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR NOT NULL,
    capacidad INTEGER NOT NULL,
    activa BOOLEAN DEFAULT TRUE NOT NULL,
    CONSTRAINT ck_sala_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT ck_sala_capacidad CHECK (capacidad > 0)
);

CREATE TABLE reserva (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sala_id BIGINT NOT NULL,
    fecha DATE NOT NULL,
    hora_inicio INTEGER NOT NULL,
    estado VARCHAR(10) NOT NULL,
    hora_confirmada INTEGER GENERATED ALWAYS AS
        (CASE WHEN estado = 'CONFIRMADA' THEN hora_inicio END),
    CONSTRAINT fk_reserva_sala FOREIGN KEY (sala_id) REFERENCES sala (id),
    CONSTRAINT ck_reserva_hora CHECK (hora_inicio BETWEEN 8 AND 17),
    CONSTRAINT ck_reserva_estado CHECK (estado IN ('CONFIRMADA', 'CANCELADA')),
    -- Las canceladas conservan su historial y no ocupan la franja.
    CONSTRAINT uk_reserva_franja_confirmada UNIQUE NULLS DISTINCT (sala_id, fecha, hora_confirmada)
);
