-- Ejecutar UNA VEZ en la base que utiliza GESTION2.
-- Esta consulta permite identificar correos repetidos antes de crear el índice.
-- Si devuelve filas, corrige esos registros manualmente antes de ejecutar ALTER.
SELECT LOWER(TRIM(`correo`)) AS `correoNormalizado`, COUNT(*) AS `repeticiones`
FROM `Usuario`
GROUP BY LOWER(TRIM(`correo`))
HAVING COUNT(*) > 1;

-- No elimina ni fusiona cuentas. Si existen duplicados, el índice único se rechaza.
ALTER TABLE `Usuario`
    ADD COLUMN `correoNormalizado` VARCHAR(255)
        GENERATED ALWAYS AS (LOWER(TRIM(`correo`))) STORED,
    ADD UNIQUE KEY `uk_usuario_correo_normalizado` (`correoNormalizado`);
