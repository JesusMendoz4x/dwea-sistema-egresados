-- HU 10: Reacciones y comentarios persistentes sobre publicaciones institucionales.
-- Ejecutar UNA VEZ sobre la base de datos que usa GESTION2 (o usar docs/sql/script-unico.sql).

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
