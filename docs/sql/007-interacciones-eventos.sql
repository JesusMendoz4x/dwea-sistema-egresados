-- HU 10: Reacciones y comentarios persistentes sobre eventos institucionales.
-- Ejecutar UNA VEZ sobre la base de datos que usa GESTION2 (o usar docs/sql/script-unico.sql).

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
