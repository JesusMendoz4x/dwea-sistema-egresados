package logneg;

import java.io.Serializable;

/**
 * Contacto disponible en el chat con sus datos académicos para filtrado.
 */
public class ContactoChat implements Serializable {

    private static final long serialVersionUID = 1L;
    private final Integer idUsuario;
    private final String nombre;
    private final String correo;
    private final String rol;
    private final String carrera;
    private final Integer anioEgreso;

    public ContactoChat(Integer idUsuario, String nombre, String correo,
            String rol, String carrera, Integer anioEgreso) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.carrera = carrera;
        this.anioEgreso = anioEgreso;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getRol() {
        return rol;
    }

    public String getCarrera() {
        return carrera;
    }

    public Integer getAnioEgreso() {
        return anioEgreso;
    }

    public String getSubtitulo() {
        boolean tieneCarrera = carrera != null && !carrera.trim().isEmpty();
        if (tieneCarrera && anioEgreso != null) {
            return carrera + " · " + anioEgreso;
        }
        if (tieneCarrera) {
            return carrera;
        }
        if (anioEgreso != null) {
            return "Egreso " + anioEgreso;
        }
        return rol == null ? "" : rol;
    }
}
