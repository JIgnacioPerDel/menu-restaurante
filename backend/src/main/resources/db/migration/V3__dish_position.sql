-- Orden de los platos dentro de su categoría (antes salían por orden alfabético)
ALTER TABLE dishes ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
