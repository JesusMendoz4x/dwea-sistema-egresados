-- Ejecutar UNA VEZ sobre la misma base que usa GESTION2, antes de desplegar.
-- Compatible con MySQL. No elimina ni modifica los datos existentes.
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
) ENGINE=InnoDB;
