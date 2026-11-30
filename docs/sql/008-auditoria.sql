-- HU 19: Historial de auditoría de acciones críticas (validaciones, publicaciones, cambios de rol).
-- Seguro de ejecutar en bases existentes o nuevas (MySQL 8).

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
