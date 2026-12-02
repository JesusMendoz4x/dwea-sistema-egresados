package logneg;

import java.io.Serializable;
import java.math.BigDecimal;

public class FilaReporteEmpleabilidad implements Serializable {

    private static final long serialVersionUID = 1L;
    private final String etiqueta;
    private final long registros;
    private final long egresados;
    private final BigDecimal salarioPromedio;

    public FilaReporteEmpleabilidad(String etiqueta, long registros, long egresados, BigDecimal salarioPromedio) {
        this.etiqueta = etiqueta;
        this.registros = registros;
        this.egresados = egresados;
        this.salarioPromedio = salarioPromedio;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public long getRegistros() {
        return registros;
    }

    public long getEgresados() {
        return egresados;
    }

    public BigDecimal getSalarioPromedio() {
        return salarioPromedio;
    }
}
