package logneg;

import modelo.Usuario;

/**
 * Identidad y versión leídas junto con la contraseña que se verificó.
 */
public final class AccesoAutenticado {

    private final Usuario usuario;
    private final long version;

    public AccesoAutenticado(Usuario usuario, long version) {
        this.usuario = usuario;
        this.version = version;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public long getVersion() {
        return version;
    }
}
