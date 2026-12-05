-- Datos iniciales del catálogo (spec «Datos iniciales (semilla)», FR-017, D8, D23, RN-12).
-- Todos Activos, con códigos propios, sin solicitud de origen y sin fecha de vigencia desde.

INSERT INTO color_group (code, name, value_required, parent_rule) VALUES
    ('BASIC',       'Básico',          TRUE,  'NOT_ALLOWED'),
    ('HEXADECIMAL', 'Específico',      TRUE,  'REQUIRED'),
    ('RAL',         'RAL',             TRUE,  'OPTIONAL'),
    ('PANTONE',     'PANTONE',         TRUE,  'OPTIONAL'),
    ('VITA',        'VITA',            TRUE,  'OPTIONAL'),
    ('CMYK',        'CMYK',            TRUE,  'OPTIONAL'),
    ('COLOR_INDEX', 'Índice de color', TRUE,  'OPTIONAL'),
    ('EXCEPTION',   'Excepción',       FALSE, 'NOT_ALLOWED');

INSERT INTO color (code, name, name_key, group_code, value, status, protected_record) VALUES
    ('BAS-001', 'Negro',    'Negro',    'BASIC', '#000000', 'ACTIVE', FALSE),
    ('BAS-002', 'Blanco',   'Blanco',   'BASIC', '#FFFFFF', 'ACTIVE', FALSE),
    ('BAS-003', 'Rojo',     'Rojo',     'BASIC', '#FF0000', 'ACTIVE', FALSE),
    ('BAS-004', 'Verde',    'Verde',    'BASIC', '#008000', 'ACTIVE', FALSE),
    ('BAS-005', 'Azul',     'Azul',     'BASIC', '#0000FF', 'ACTIVE', FALSE),
    ('BAS-006', 'Amarillo', 'Amarillo', 'BASIC', '#FFFF00', 'ACTIVE', FALSE),
    ('BAS-007', 'Naranja',  'Naranja',  'BASIC', '#FFA500', 'ACTIVE', FALSE),
    ('BAS-008', 'Morado',   'Morado',   'BASIC', '#800080', 'ACTIVE', FALSE),
    ('BAS-009', 'Marrón',   'Marrón',   'BASIC', '#A52A2A', 'ACTIVE', FALSE),
    ('BAS-010', 'Gris',     'Gris',     'BASIC', '#808080', 'ACTIVE', FALSE),
    ('BAS-011', 'Rosa',     'Rosa',     'BASIC', '#FFC0CB', 'ACTIVE', FALSE),
    ('BAS-012', 'Cian',     'Cian',     'BASIC', '#00FFFF', 'ACTIVE', FALSE),
    ('EXC-001', 'Transparente', 'Transparente', 'EXCEPTION', NULL, 'ACTIVE', TRUE),
    ('EXC-002', 'Bicolor',      'Bicolor',      'EXCEPTION', NULL, 'ACTIVE', TRUE),
    ('EXC-003', 'Tricolor',     'Tricolor',     'EXCEPTION', NULL, 'ACTIVE', TRUE),
    ('EXC-004', 'Multicolor',   'Multicolor',   'EXCEPTION', NULL, 'ACTIVE', TRUE);

INSERT INTO sequence_counter (name, next_value) VALUES
    ('COLOR', 1),
    ('REQUEST', 1);
