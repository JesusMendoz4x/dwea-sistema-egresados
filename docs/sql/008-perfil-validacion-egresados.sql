-- HU 4/HU 5: perfil profesional editable y validación por parte del directivo.
-- Ejecutar UNA VEZ sobre la base de datos que usa GESTION2 (o usar docs/sql/script-unico.sql).

CREATE TABLE IF NOT EXISTS `FormacionAcademica` (
    `idFormacion` INT NOT NULL AUTO_INCREMENT,
    `institucion` VARCHAR(255) NULL,
    `titulo` VARCHAR(255) NULL,
    `area` VARCHAR(255) NULL,
    `fechaInicio` DATE NULL,
    `fechaFin` DATE NULL,
    `idEgresado` INT NOT NULL,
    PRIMARY KEY (`idFormacion`),
    KEY `ix_formacion_egresado` (`idEgresado`),
    CONSTRAINT `fk_formacion_egresado` FOREIGN KEY (`idEgresado`) REFERENCES `Egresado` (`idEgresado`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ExperienciaLaboral` (
    `idExperiencia` INT NOT NULL AUTO_INCREMENT,
    `empresa` VARCHAR(255) NULL,
    `puesto` VARCHAR(255) NULL,
    `descripcion` VARCHAR(1000) NULL,
    `fechaInicio` DATE NULL,
    `fechaFin` DATE NULL,
    `actual` BOOLEAN NULL,
    `idEgresado` INT NOT NULL,
    PRIMARY KEY (`idExperiencia`),
    KEY `ix_experiencia_egresado` (`idEgresado`),
    CONSTRAINT `fk_experiencia_egresado` FOREIGN KEY (`idEgresado`) REFERENCES `Egresado` (`idEgresado`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Habilidad` (
    `idHabilidad` INT NOT NULL AUTO_INCREMENT,
    `nombre` VARCHAR(120) NULL,
    `nivel` VARCHAR(30) NULL,
    `idEgresado` INT NOT NULL,
    PRIMARY KEY (`idHabilidad`),
    KEY `ix_habilidad_egresado` (`idEgresado`),
    CONSTRAINT `fk_habilidad_egresado` FOREIGN KEY (`idEgresado`) REFERENCES `Egresado` (`idEgresado`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `EnlacePortafolio` (
    `idEnlace` INT NOT NULL AUTO_INCREMENT,
    `nombre` VARCHAR(120) NULL,
    `url` VARCHAR(500) NULL,
    `idEgresado` INT NOT NULL,
    PRIMARY KEY (`idEnlace`),
    KEY `ix_enlace_egresado` (`idEgresado`),
    CONSTRAINT `fk_enlace_egresado` FOREIGN KEY (`idEgresado`) REFERENCES `Egresado` (`idEgresado`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Egresado` ADD COLUMN `telefono` VARCHAR(30) NULL', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Egresado' AND COLUMN_NAME = 'telefono'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Egresado` ADD COLUMN `ciudad` VARCHAR(120) NULL', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Egresado' AND COLUMN_NAME = 'ciudad'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Egresado` ADD COLUMN `resumen` VARCHAR(1000) NULL', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Egresado' AND COLUMN_NAME = 'resumen'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Egresado` ADD COLUMN `estadoValidacion` VARCHAR(20) NULL', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Egresado' AND COLUMN_NAME = 'estadoValidacion'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Egresado` ADD COLUMN `comentarioValidacion` VARCHAR(1000) NULL', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Egresado' AND COLUMN_NAME = 'comentarioValidacion'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Egresado` ADD COLUMN `fechaEnvioValidacion` DATETIME NULL', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Egresado' AND COLUMN_NAME = 'fechaEnvioValidacion'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Egresado` ADD COLUMN `fechaValidacion` DATETIME NULL', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Egresado' AND COLUMN_NAME = 'fechaValidacion'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

-- Las cuentas registradas antes de este cambio que ya confirmaron su correo
-- quedaron como Pendiente y aparecerán en la bandeja del directivo.
