-- Historial de chats: conversaciones con el asistente y entrevistas de práctica.
-- Se incluye también en schema.sql; este archivo sirve para agregarlas a una
-- base que ya existe, sin borrar nada:
--   psql -U postgres -d entrevistia -f db/chats.sql

-- Una conversación de un usuario (el "sub" del token de Firebase).
-- tipo: ASISTENTE (chat de vacantes) o ENTREVISTA (práctica con un CV).
CREATE TABLE IF NOT EXISTS conversaciones (
    id_conversacion SERIAL PRIMARY KEY,
    firebase_uid    VARCHAR(128) NOT NULL,
    tipo            VARCHAR(20)  NOT NULL CHECK (tipo IN ('ASISTENTE', 'ENTREVISTA')),
    titulo          VARCHAR(120) NOT NULL,
    id_cv           INTEGER      REFERENCES cvs (id_cv) ON DELETE CASCADE,
    id_vacante      INTEGER      REFERENCES vacantes (id_vacante) ON DELETE SET NULL,
    terminada       BOOLEAN      NOT NULL DEFAULT false,
    creado_en       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    actualizado_en  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_conversaciones_usuario ON conversaciones (firebase_uid, tipo);

-- Cada mensaje de una conversación. Al borrar la conversación (o su CV)
-- se borran sus mensajes (ON DELETE CASCADE).
-- ids_vacantes: vacantes que mencionó el asistente, separadas por coma.
CREATE TABLE IF NOT EXISTS mensajes (
    id_mensaje      SERIAL PRIMARY KEY,
    id_conversacion INTEGER     NOT NULL REFERENCES conversaciones (id_conversacion) ON DELETE CASCADE,
    rol             VARCHAR(10) NOT NULL CHECK (rol IN ('user', 'assistant')),
    texto           TEXT        NOT NULL,
    ids_vacantes    VARCHAR(100),
    creado_en       TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_mensajes_conversacion ON mensajes (id_conversacion);
