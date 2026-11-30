-- Instalación NUEVA de gestion_egresados (MySQL 5.7+/8).
-- Esquema basado en las entidades JPA actuales; no es un respaldo de una BD existente.
-- Incluye los cambios de las migraciones 001, 002 y 003: NO ejecutarlas después.
-- Ejecutar solo sobre una base vacía. No contiene DROP, datos personales ni contraseñas.
-- Para usar otro nombre, ajustar CREATE DATABASE y USE, y el recurso JDBC GESTION2.
CREATE DATABASE IF NOT EXISTS `gestion_egresados`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `gestion_egresados`;
SET NAMES utf8mb4;

CREATE TABLE `Usuario` (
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

CREATE TABLE `Empresa` (
    `idEmpresa` INT NOT NULL AUTO_INCREMENT,
    `nombre` VARCHAR(255) NOT NULL,
    `sector` VARCHAR(255) NULL,
    `ubicacion` VARCHAR(160) NULL,
    `contacto` VARCHAR(300) NULL,
    PRIMARY KEY (`idEmpresa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Administrador` (
    `numeroTarjeta` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    PRIMARY KEY (`numeroTarjeta`),
    CONSTRAINT `fk_admin_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Egresado` (
    `idEgresado` INT NOT NULL AUTO_INCREMENT,
    `carrera` VARCHAR(255) NULL,
    `añoEgreso` INT NULL,
    `idUsuario` INT NOT NULL,
    PRIMARY KEY (`idEgresado`),
    CONSTRAINT `fk_egresado_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `CuentaAcceso` (
    `idCuentaAcceso` INT NOT NULL AUTO_INCREMENT,
    `idUsuario` INT NOT NULL,
    `hashClave` VARCHAR(255) NOT NULL,
    `correoConfirmado` BOOLEAN NOT NULL DEFAULT TRUE,
    `versionSesion` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`idCuentaAcceso`),
    UNIQUE KEY `uk_cuenta_usuario` (`idUsuario`),
    CONSTRAINT `fk_cuenta_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Catalogo` (
    `idCatalogo` INT NOT NULL AUTO_INCREMENT,
    `categoria` VARCHAR(60) NOT NULL,
    `valor` VARCHAR(255) NOT NULL,
    PRIMARY KEY (`idCatalogo`),
    UNIQUE KEY `uk_catalogo_categoria_valor` (`categoria`, `valor`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Vacante` (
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

CREATE TABLE `publicacionVacante` (
    `idPublicacionVacante` INT NOT NULL AUTO_INCREMENT,
    `fechaPublicacion` DATE NULL,
    `idVacante` INT NOT NULL,
    PRIMARY KEY (`idPublicacionVacante`),
    KEY `ix_publicacion_vacante_fecha` (`idVacante`, `fechaPublicacion`),
    CONSTRAINT `fk_publicacion_vacante` FOREIGN KEY (`idVacante`) REFERENCES `Vacante` (`idVacante`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Conversacion` (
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

CREATE TABLE `Mensaje` (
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

CREATE TABLE `Notificacion` (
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

CREATE TABLE `Evento` (
    `idEvento` INT NOT NULL AUTO_INCREMENT,
    `titulo` VARCHAR(255) NOT NULL,
    `tipo` VARCHAR(255) NOT NULL,
    `fecha` DATETIME NOT NULL,
    `sede` VARCHAR(255) NOT NULL,
    `descripcion` VARCHAR(1000) NULL,
    PRIMARY KEY (`idEvento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `visualizacionVacante` (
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

CREATE TABLE `ReaccionPublicacion` (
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

CREATE TABLE `ComentarioPublicacion` (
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

CREATE TABLE `PreferenciaNotificacion` (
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

CREATE TABLE `ReaccionEvento` (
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

CREATE TABLE `ComentarioEvento` (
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


CREATE TABLE `TokenAcceso` (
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

CREATE TABLE `NotificacionLeida` (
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

CREATE TABLE `Auditoria` (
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

CREATE TABLE `ComentarioVacante` (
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

CREATE TABLE `MeGustaVacante` (
    `idVacante` INT NOT NULL,
    `idUsuario` INT NOT NULL,
    PRIMARY KEY (`idVacante`, `idUsuario`),
    CONSTRAINT `fk_megusta_vacante` FOREIGN KEY (`idVacante`) REFERENCES `Vacante` (`idVacante`) ON DELETE CASCADE,
    CONSTRAINT `fk_megusta_usuario` FOREIGN KEY (`idUsuario`) REFERENCES `Usuario` (`idUsuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
