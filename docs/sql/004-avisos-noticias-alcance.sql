-- HU 9: Avisos y noticias con alcance (Todos, Carrera, Individual) y cuerpo amplio.
-- Ejecutar UNA VEZ sobre la base de datos que usa GESTION2 (o usar docs/sql/script-unico.sql).
-- Conserva los datos existentes; los avisos previos quedan marcados como 'Individual'.

ALTER TABLE `Notificacion`
    MODIFY COLUMN `cuerpo` VARCHAR(1000) NULL,
    MODIFY COLUMN `idUsuario` INT NULL,
    ADD COLUMN `alcance` VARCHAR(20) NULL AFTER `cuerpo`,
    ADD COLUMN `carrera` VARCHAR(255) NULL AFTER `alcance`;

UPDATE `Notificacion`
SET `alcance` = 'Individual'
WHERE `idNotificacion` > 0 AND `alcance` IS NULL AND `idUsuario` IS NOT NULL;
