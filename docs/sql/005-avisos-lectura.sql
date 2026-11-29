-- Control de lectura de avisos por egresado (badge de notificaciones no leídas).
-- Ejecutar UNA VEZ sobre la base de datos que usa GESTION2 (o usar docs/sql/script-unico.sql).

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
