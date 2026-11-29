-- MySQL: ejecutar UNA VEZ sobre la base de datos que usa GESTION2.
-- Primero respalda la base. Los registros existentes conservan NULL.
ALTER TABLE `Vacante`
    ADD COLUMN `salarioMensual` DECIMAL(12,2) NULL,
    ADD COLUMN `modalidad` VARCHAR(20) NULL,
    ADD COLUMN `jornada` VARCHAR(30) NULL;
