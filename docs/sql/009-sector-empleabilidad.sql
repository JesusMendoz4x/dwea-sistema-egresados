-- HU17: sector controlado para empresas y análisis de inserción laboral.
-- Ejecutar sobre gestion_egresados. Es seguro repetirlo.
USE `gestion_egresados`;
SET NAMES utf8mb4;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `Empresa` ADD COLUMN `sector` VARCHAR(255) NULL',
        'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'Empresa'
      AND COLUMN_NAME = 'sector'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;
