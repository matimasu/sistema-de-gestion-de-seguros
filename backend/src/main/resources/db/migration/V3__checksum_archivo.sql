-- Seccion 17 del informe: SHA-256 por archivo (integridad, deteccion de duplicados, auditoria).
-- Nullable porque los archivos ya subidos antes de esta migracion no tienen checksum calculado.
ALTER TABLE archivo_adjunto
    ADD COLUMN checksum VARCHAR(64) NULL AFTER ruta_almacenamiento;
