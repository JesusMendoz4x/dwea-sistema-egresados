-- Instalación o actualización de sistema-residentes (MySQL 5.7+/8).
-- Ejecutar este único archivo sobre la base local que usa GESTION2.
-- Conserva los datos existentes. Puede repetirse: agrega solo los cambios pendientes.
-- No es una copia de datos de una base externa; parte del modelo JPA del proyecto.
-- Si usas otro nombre, cambia CREATE DATABASE y USE, y configura GESTION2 en Payara.

CREATE DATABASE IF NOT EXISTS `gestion_egresados`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `gestion_egresados`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `Usuario` (
    `idUsuario` INT NOT NULL AUTO_INCREMENT,
    `nombre` VARCHAR(255) NOT NULL,
    `correo` VARCHAR(255) NOT NULL,
    `correoNormalizado` VARCHAR(255) GENERATED ALWAYS AS (LOWER(TRIM(`correo`))) STORED,
    `estado` VARCHAR(255) NULL,
    `numeroTarjeta` INT NULL,
    `carrera` VARCHAR(255) NULL,
    `añoEgreso` INT NULL,
    `rol` VARCHAR(255) NULL,
    UNIQUE KEY `uk_usuario_correo_normalizado` (`correoNormalizado`),
    PRIMARY KEY (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Empresa` (
    `idEmpresa` INT NOT NULL AUTO_INCREMENT,
    `nombre` VARCHAR(255) NOT NULL,
    `sector` VARCHAR(255) NULL,
    `ubicacion` VARCHAR(160) NULL,
    `contacto` VARCHAR(300) NULL,
    PRIMARY KEY (`idEmpresa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Administrador` (
    `numeroTarjeta` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    PRIMARY KEY (`numeroTarjeta`),
    CONSTRAINT `fk_admin_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Egresado` (
    `idEgresado` INT NOT NULL AUTO_INCREMENT,
    `carrera` VARCHAR(255) NULL,
    `añoEgreso` INT NULL,
    `telefono` VARCHAR(30) NULL,
    `ciudad` VARCHAR(120) NULL,
    `resumen` VARCHAR(1000) NULL,
    `estadoValidacion` VARCHAR(20) NULL,
    `comentarioValidacion` VARCHAR(1000) NULL,
    `fechaEnvioValidacion` DATETIME NULL,
    `fechaValidacion` DATETIME NULL,
    `idUsuario` INT NOT NULL,
    PRIMARY KEY (`idEgresado`),
    CONSTRAINT `fk_egresado_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- HU 4: formación académica, trayectoria laboral, habilidades y enlaces del egresado.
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

CREATE TABLE IF NOT EXISTS `CuentaAcceso` (
    `idCuentaAcceso` INT NOT NULL AUTO_INCREMENT,
    `idUsuario` INT NOT NULL,
    `hashClave` VARCHAR(255) NOT NULL,
    `correoConfirmado` BOOLEAN NOT NULL DEFAULT TRUE,
    `versionSesion` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`idCuentaAcceso`),
    UNIQUE KEY `uk_cuenta_usuario` (`idUsuario`),
    CONSTRAINT `fk_cuenta_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Catalogo` (
    `idCatalogo` INT NOT NULL AUTO_INCREMENT,
    `categoria` VARCHAR(60) NOT NULL,
    `valor` VARCHAR(255) NOT NULL,
    PRIMARY KEY (`idCatalogo`),
    UNIQUE KEY `uk_catalogo_categoria_valor` (`categoria`, `valor`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Vacante` (
    `idVacante` INT NOT NULL AUTO_INCREMENT,
    `puesto` VARCHAR(255) NULL,
    `requisitos` VARCHAR(255) NULL,
    `descripcion` VARCHAR(1000) NULL,
    `ubicacion` VARCHAR(255) NULL,
    `vigencia` DATE NULL,
    `salarioMensual` DECIMAL(12,2) NULL,
    `modalidad` VARCHAR(20) NULL,
    `jornada` VARCHAR(30) NULL,
    `idEmpresa` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    PRIMARY KEY (`idVacante`),
    CONSTRAINT `fk_vacante_empresa` FOREIGN KEY (`idEmpresa`) REFERENCES `Empresa` (`idEmpresa`),
    CONSTRAINT `fk_vacante_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `publicacionVacante` (
    `idPublicacionVacante` INT NOT NULL AUTO_INCREMENT,
    `fechaPublicacion` DATE NULL,
    `idVacante` INT NOT NULL,
    PRIMARY KEY (`idPublicacionVacante`),
    KEY `ix_publicacion_vacante_fecha` (`idVacante`, `fechaPublicacion`),
    CONSTRAINT `fk_publicacion_vacante` FOREIGN KEY (`idVacante`) REFERENCES `Vacante` (`idVacante`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Conversacion` (
    `idConversacion` INT NOT NULL AUTO_INCREMENT,
    `asunto` VARCHAR(255) NULL,
    `fechaCreacion` DATE NULL,
    `fechaUltimActividad` DATE NULL,
    `estadoConversacion` VARCHAR(255) NULL,
    `idUsuario1` INT NOT NULL,
    `idUsuario2` INT NOT NULL,
    PRIMARY KEY (`idConversacion`),
    CONSTRAINT `fk_conversacion_usuario1` FOREIGN KEY (`idUsuario1`) REFERENCES `Usuario` (`idUsuario`),
    CONSTRAINT `fk_conversacion_usuario2` FOREIGN KEY (`idUsuario2`) REFERENCES `Usuario` (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Mensaje` (
    `idMensaje` INT NOT NULL AUTO_INCREMENT,
    `contenido` VARCHAR(1000) NULL,
    `fechaHoraEnvio` DATETIME NULL,
    `leido` BOOLEAN NULL,
    `idConversacion` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    PRIMARY KEY (`idMensaje`),
    CONSTRAINT `fk_mensaje_conversacion` FOREIGN KEY (`idConversacion`) REFERENCES `Conversacion` (`idConversacion`),
    CONSTRAINT `fk_mensaje_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Notificacion` (
    `idNotificacion` INT NOT NULL AUTO_INCREMENT,
    `titulo` VARCHAR(255) NULL,
    `tipo` VARCHAR(255) NULL,
    `cuerpo` VARCHAR(1000) NULL,
    `alcance` VARCHAR(20) NULL,
    `carrera` VARCHAR(255) NULL,
    `enlaceDirecto` VARCHAR(255) NULL,
    `fechaEmision` DATE NULL,
    `idUsuario` INT NULL,
    PRIMARY KEY (`idNotificacion`),
    CONSTRAINT `fk_notificacion_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Evento` (
    `idEvento` INT NOT NULL AUTO_INCREMENT,
    `titulo` VARCHAR(255) NOT NULL,
    `tipo` VARCHAR(255) NOT NULL,
    `fecha` DATETIME NOT NULL,
    `sede` VARCHAR(255) NOT NULL,
    `descripcion` VARCHAR(1000) NULL,
    PRIMARY KEY (`idEvento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `visualizacionVacante` (
    `idVisualizacion` BIGINT NOT NULL AUTO_INCREMENT,
    `idVacante` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    `fecha` DATE NOT NULL,
    PRIMARY KEY (`idVisualizacion`),
    UNIQUE KEY `uk_visualizacion_dia` (`idVacante`, `idUsuario`, `fecha`),
    KEY `ix_visualizacion_fecha_usuario` (`fecha`, `idUsuario`),
    CONSTRAINT `fk_visualizacion_vacante` FOREIGN KEY (`idVacante`) REFERENCES `Vacante` (`idVacante`) ON DELETE CASCADE,
    CONSTRAINT `fk_visualizacion_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE IF NOT EXISTS `TokenAcceso` (
    `idTokenAcceso` BIGINT NOT NULL AUTO_INCREMENT,
    `idCuentaAcceso` INT NOT NULL,
    `tipo` VARCHAR(24) NOT NULL,
    `correoDestino` VARCHAR(255) NOT NULL,
    `versionCuenta` BIGINT NOT NULL,
    `hashCodigo` VARCHAR(64) NOT NULL,
    `sal` VARCHAR(32) NOT NULL,
    `creado` DATETIME NOT NULL,
    `vence` DATETIME NOT NULL,
    `ventanaInicio` DATETIME NOT NULL,
    `envios` INT NOT NULL,
    `intentos` INT NOT NULL,
    `usado` BOOLEAN NOT NULL,
    PRIMARY KEY (`idTokenAcceso`),
    UNIQUE KEY `uk_token_cuenta_tipo` (`idCuentaAcceso`, `tipo`),
    CONSTRAINT `fk_token_cuenta` FOREIGN KEY (`idCuentaAcceso`) REFERENCES `CuentaAcceso` (`idCuentaAcceso`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ReaccionPublicacion` (
    `idReaccion` INT NOT NULL AUTO_INCREMENT,
    `idNotificacion` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    `tipo` VARCHAR(30) NOT NULL,
    `fecha` DATETIME NULL,
    PRIMARY KEY (`idReaccion`),
    UNIQUE KEY `uk_reaccion_pub_usuario` (`idNotificacion`, `idUsuario`),
    CONSTRAINT `fk_reaccion_notificacion` FOREIGN KEY (`idNotificacion`) REFERENCES `Notificacion` (`idNotificacion`) ON DELETE CASCADE,
    CONSTRAINT `fk_reaccion_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ComentarioPublicacion` (
    `idComentario` INT NOT NULL AUTO_INCREMENT,
    `idNotificacion` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    `contenido` VARCHAR(500) NOT NULL,
    `fecha` DATETIME NULL,
    PRIMARY KEY (`idComentario`),
    KEY `ix_comentario_notificacion_fecha` (`idNotificacion`, `fecha`),
    CONSTRAINT `fk_comentario_notificacion` FOREIGN KEY (`idNotificacion`) REFERENCES `Notificacion` (`idNotificacion`) ON DELETE CASCADE,
    CONSTRAINT `fk_comentario_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `PreferenciaNotificacion` (
    `idPreferencia` INT NOT NULL AUTO_INCREMENT,
    `idUsuario` INT NOT NULL,
    `avisos` BOOLEAN NOT NULL DEFAULT TRUE,
    `vacantes` BOOLEAN NOT NULL DEFAULT TRUE,
    `eventos` BOOLEAN NOT NULL DEFAULT TRUE,
    `mensajes` BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (`idPreferencia`),
    UNIQUE KEY `uk_preferencia_usuario` (`idUsuario`),
    CONSTRAINT `fk_preferencia_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ReaccionEvento` (
    `idReaccionEvento` INT NOT NULL AUTO_INCREMENT,
    `idEvento` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    `tipo` VARCHAR(30) NOT NULL,
    `fecha` DATETIME NULL,
    PRIMARY KEY (`idReaccionEvento`),
    UNIQUE KEY `uk_reaccion_evento_usuario` (`idEvento`, `idUsuario`),
    CONSTRAINT `fk_reaccion_evento` FOREIGN KEY (`idEvento`) REFERENCES `Evento` (`idEvento`) ON DELETE CASCADE,
    CONSTRAINT `fk_reaccion_evento_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ComentarioEvento` (
    `idComentarioEvento` INT NOT NULL AUTO_INCREMENT,
    `idEvento` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    `contenido` VARCHAR(500) NOT NULL,
    `fecha` DATETIME NULL,
    PRIMARY KEY (`idComentarioEvento`),
    KEY `ix_comentario_evento_fecha` (`idEvento`, `fecha`),
    CONSTRAINT `fk_comentario_evento` FOREIGN KEY (`idEvento`) REFERENCES `Evento` (`idEvento`) ON DELETE CASCADE,
    CONSTRAINT `fk_comentario_evento_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `NotificacionLeida` (
    `idNotificacionLeida` BIGINT NOT NULL AUTO_INCREMENT,
    `idNotificacion` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    `fechaLectura` DATETIME NOT NULL,
    PRIMARY KEY (`idNotificacionLeida`),
    UNIQUE KEY `uk_notificacion_leida_usuario` (`idNotificacion`, `idUsuario`),
    KEY `ix_notificacion_leida_usuario` (`idUsuario`, `idNotificacion`),
    CONSTRAINT `fk_notificacion_leida_notificacion` FOREIGN KEY (`idNotificacion`) REFERENCES `Notificacion` (`idNotificacion`) ON DELETE CASCADE,
    CONSTRAINT `fk_notificacion_leida_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `Auditoria` (
    `idAuditoria` INT NOT NULL AUTO_INCREMENT,
    `idUsuario` INT NULL,
    `nombreUsuario` VARCHAR(255) NOT NULL,
    `rolUsuario` VARCHAR(50) NOT NULL,
    `categoria` VARCHAR(40) NOT NULL,
    `accion` VARCHAR(120) NOT NULL,
    `entidad` VARCHAR(60) NOT NULL,
    `idEntidad` INT NULL,
    `detalle` VARCHAR(1000) NOT NULL,
    `fecha` DATETIME NOT NULL,
    PRIMARY KEY (`idAuditoria`),
    KEY `ix_auditoria_fecha` (`fecha`),
    KEY `ix_auditoria_usuario` (`idUsuario`),
    KEY `ix_auditoria_categoria` (`categoria`),
    CONSTRAINT `fk_auditoria_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Completar las columnas de instalaciones anteriores.

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `Vacante` ADD COLUMN `salarioMensual` DECIMAL(12,2) NULL',
        'SELECT ''Vacante.salarioMensual ya está disponible'' AS detalle')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'Vacante' AND COLUMN_NAME = 'salarioMensual'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `Vacante` ADD COLUMN `modalidad` VARCHAR(20) NULL',
        'SELECT ''Vacante.modalidad ya está disponible'' AS detalle')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'Vacante' AND COLUMN_NAME = 'modalidad'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `Vacante` ADD COLUMN `jornada` VARCHAR(30) NULL',
        'SELECT ''Vacante.jornada ya está disponible'' AS detalle')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'Vacante' AND COLUMN_NAME = 'jornada'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `Usuario` ADD COLUMN `correoNormalizado` VARCHAR(255) GENERATED ALWAYS AS (LOWER(TRIM(`correo`))) STORED',
        'SELECT ''Usuario.correoNormalizado ya está disponible'' AS detalle')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'Usuario' AND COLUMN_NAME = 'correoNormalizado'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

-- Los correos repetidos impiden agregar la restricción: no se borran ni fusionan cuentas.
-- Si esta consulta devuelve filas y el índice aún falta, corrígelas y vuelve a ejecutar el archivo.
SELECT LOWER(TRIM(`correo`)) AS `correoNormalizado`, COUNT(*) AS `repeticiones`
FROM `Usuario`
GROUP BY LOWER(TRIM(`correo`))
HAVING COUNT(*) > 1;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `Usuario` ADD UNIQUE KEY `uk_usuario_correo_normalizado` (`correoNormalizado`)',
        'SELECT ''El índice único de correo ya está disponible'' AS detalle')
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Usuario'
      AND INDEX_NAME = 'uk_usuario_correo_normalizado' AND NON_UNIQUE = 0
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `CuentaAcceso` ADD COLUMN `correoConfirmado` BOOLEAN NOT NULL DEFAULT TRUE', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'CuentaAcceso' AND COLUMN_NAME = 'correoConfirmado'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `CuentaAcceso` ADD COLUMN `versionSesion` BIGINT NOT NULL DEFAULT 0', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'CuentaAcceso' AND COLUMN_NAME = 'versionSesion'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `TokenAcceso` ADD COLUMN `correoDestino` VARCHAR(255) NOT NULL DEFAULT ''''', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'TokenAcceso' AND COLUMN_NAME = 'correoDestino'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `TokenAcceso` ADD COLUMN `versionCuenta` BIGINT NOT NULL DEFAULT 0', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'TokenAcceso' AND COLUMN_NAME = 'versionCuenta'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

-- HU 9: Avisos y noticias con alcance (Todos, Carrera, Individual) y cuerpo amplio.
ALTER TABLE `Notificacion`
    MODIFY COLUMN `cuerpo` VARCHAR(1000) NULL,
    MODIFY COLUMN `idUsuario` INT NULL;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Notificacion` ADD COLUMN `alcance` VARCHAR(20) NULL AFTER `cuerpo`', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Notificacion' AND COLUMN_NAME = 'alcance'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Notificacion` ADD COLUMN `carrera` VARCHAR(255) NULL AFTER `alcance`', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Notificacion' AND COLUMN_NAME = 'carrera'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

UPDATE `Notificacion`
SET `alcance` = 'Individual'
WHERE `idNotificacion` > 0 AND `alcance` IS NULL AND `idUsuario` IS NOT NULL;

-- HU 4/HU 5: datos personales, estado de validación y fechas del perfil del egresado.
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

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Empresa` ADD COLUMN `sector` VARCHAR(255) NULL', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Empresa' AND COLUMN_NAME = 'sector'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Empresa` ADD COLUMN `ubicacion` VARCHAR(160) NULL', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Empresa' AND COLUMN_NAME = 'ubicacion'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

SET @residentes_ddl = (
    SELECT IF(COUNT(*) = 0, 'ALTER TABLE `Empresa` ADD COLUMN `contacto` VARCHAR(300) NULL', 'SELECT 1 AS cambio_ya_aplicado')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Empresa' AND COLUMN_NAME = 'contacto'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

-- Recupera el correo anterior si existe y el nuevo campo sigue vacío.
SET @residentes_ddl = (
    SELECT IF(COUNT(*) > 0,
        'UPDATE `Empresa` SET `contacto` = TRIM(`correoContacto`) WHERE `contacto` IS NULL AND CHAR_LENGTH(TRIM(`correoContacto`)) > 0',
        'SELECT 1 AS sin_correo_anterior')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Empresa'
        AND COLUMN_NAME = 'correoContacto'
);
PREPARE residentes_stmt FROM @residentes_ddl;
EXECUTE residentes_stmt;
DEALLOCATE PREPARE residentes_stmt;

CREATE TABLE IF NOT EXISTS `ComentarioVacante` (
    `idComentario` INT NOT NULL AUTO_INCREMENT,
    `idVacante` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    `contenido` VARCHAR(500) NOT NULL,
    `fecha` DATETIME NOT NULL,
    PRIMARY KEY (`idComentario`),
    KEY `ix_comentario_vacante_fecha` (`idVacante`, `fecha`),
    CONSTRAINT `fk_comentario_vacante` FOREIGN KEY (`idVacante`) REFERENCES `Vacante` (`idVacante`) ON DELETE CASCADE,
    CONSTRAINT `fk_comentario_vacante_autor` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE IF NOT EXISTS `MeGustaVacante` (
    `idVacante` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    PRIMARY KEY (`idVacante`, `idUsuario`),
    CONSTRAINT `fk_megusta_vacante` FOREIGN KEY (`idVacante`) REFERENCES `Vacante` (`idVacante`) ON DELETE CASCADE,
    CONSTRAINT `fk_megusta_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SELECT 'Base de datos preparada. Ejecuta Clean and Build y Run en NetBeans.' AS resultado;
