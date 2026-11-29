-- HU 14: Configuración de preferencias de notificación por usuario.
-- Ejecutar UNA VEZ sobre la base de datos que usa GESTION2 (o usar docs/sql/script-unico.sql).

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
