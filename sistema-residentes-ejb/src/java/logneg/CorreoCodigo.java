package logneg;

/**
 * Evento interno transitorio. No se guarda ni se registra en logs el código
 * original.
 */
public final class CorreoCodigo {

    private final String correo;
    private final String codigo;
    private final String tipo;

    public CorreoCodigo(String correo, String codigo, String tipo) {
        this.correo = correo;
        this.codigo = codigo;
        this.tipo = tipo;
    }

    public String getCorreo() {
        return correo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTipo() {
        return tipo;
    }
}
