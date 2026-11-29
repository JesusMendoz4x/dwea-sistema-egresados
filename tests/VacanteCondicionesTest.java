import java.math.BigDecimal;
import logneg.MVacante;
import modelo.Vacante;

/** Prueba de reglas laborales sin Payara ni conexión a MySQL. */
public class VacanteCondicionesTest {
    private static int casos;

    private static Vacante vacante(String salario) {
        Vacante v = new Vacante();
        v.setModalidad("Presencial");
        v.setJornada("Tiempo completo");
        v.setSalarioMensual(salario == null ? null : new BigDecimal(salario));
        return v;
    }

    private static void aceptar(Vacante v) {
        MVacante.validarCondicionesLaborales(v);
        casos++;
    }

    private static void rechazar(Vacante v) {
        try {
            MVacante.validarCondicionesLaborales(v);
        } catch (IllegalArgumentException esperado) {
            casos++;
            return;
        }
        throw new AssertionError("Debió rechazarse una condición laboral inválida");
    }

    public static void main(String[] args) {
        aceptar(vacante(null));
        aceptar(vacante("0.01"));
        aceptar(vacante("12500.50"));
        aceptar(vacante("12500.500"));
        aceptar(vacante("9999999999.99"));
        rechazar(vacante("0"));
        rechazar(vacante("-1"));
        rechazar(vacante("10000000000"));
        rechazar(vacante("12500.501"));
        for (String modalidad : MVacante.MODALIDADES) {
            for (String jornada : MVacante.JORNADAS) {
                Vacante v = vacante(null);
                v.setModalidad(modalidad);
                v.setJornada(jornada);
                aceptar(v);
            }
        }
        Vacante v = vacante(null);
        v.setModalidad(null);
        rechazar(v);
        v.setModalidad("Opción alterada");
        rechazar(v);
        v = vacante(null);
        v.setJornada(null);
        rechazar(v);
        v.setJornada("Opción alterada");
        rechazar(v);
        System.out.println(casos + " casos correctos");
    }
}
