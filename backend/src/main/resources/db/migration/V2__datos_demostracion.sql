INSERT INTO sala (nombre, capacidad, activa) VALUES
    ('Sala Horizonte', 4, TRUE),
    ('Sala Nube', 8, TRUE),
    ('Espacio Roble', 2, TRUE),
    ('Sala Litoral', 6, FALSE);

INSERT INTO reserva (sala_id, fecha, hora_inicio, estado)
SELECT s.id,
       DATEADD('DAY', d.dias, CAST(FORMATDATETIME(CURRENT_TIMESTAMP, 'yyyy-MM-dd', 'es', 'America/Bogota') AS DATE)),
       d.hora, d.estado
FROM (VALUES
    ('Sala Horizonte', 1,  9, 'CONFIRMADA'),
    ('Sala Nube',      1, 14, 'CONFIRMADA'),
    ('Espacio Roble',  2, 11, 'CANCELADA'),
    ('Espacio Roble',  2, 16, 'CONFIRMADA')
) AS d(nombre, dias, hora, estado)
JOIN sala s ON s.nombre = d.nombre;
