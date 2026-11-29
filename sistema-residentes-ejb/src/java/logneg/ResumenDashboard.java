package logneg;

import java.io.Serializable;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Collections;

/** Totales generales, independientes del rango de las gráficas. */
public class ResumenDashboard implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int vacantes;
    private final int egresados;
    private final int mensajes;
    private final int administradores;
    private final int eventos;
    private final int credencialesPendientes;
    private final int empresas;
    private final long avisos;
    private final Map<String, Long> modalidades;

    public ResumenDashboard(int vacantes, int egresados, int mensajes, int administradores) {
        this(vacantes, egresados, mensajes, administradores, 0, 0);
    }

    public ResumenDashboard(int vacantes, int egresados, int mensajes, int administradores,
                            int eventos, int pendientes) {
        this(vacantes, egresados, mensajes, administradores, eventos, pendientes, 0, 0);
    }

    public ResumenDashboard(int vacantes, int egresados, int mensajes, int administradores,
                            int eventos, int pendientes, int empresas, long avisos) {
        this(vacantes, egresados, mensajes, administradores, eventos, pendientes, empresas, avisos,
                Collections.emptyMap());
    }

    public ResumenDashboard(int vacantes, int egresados, int mensajes, int administradores,
                            int eventos, int pendientes, int empresas, long avisos, Map<String, Long> modalidades) {
        this.vacantes = vacantes;
        this.egresados = egresados;
        this.mensajes = mensajes;
        this.administradores = administradores;
        this.eventos = eventos;
        this.credencialesPendientes = pendientes;
        this.empresas = empresas;
        this.avisos = avisos;
        this.modalidades = Collections.unmodifiableMap(new LinkedHashMap<>(modalidades));
    }

    public Map<String, Long> getModalidades() { return modalidades; }
    public int getVacantes() { return vacantes; }
    public int getEgresados() { return egresados; }
    public int getMensajes() { return mensajes; }
    public int getAdministradores() { return administradores; }
    public int getEventos() { return eventos; }
    public int getCredencialesPendientes() { return credencialesPendientes; }
    public int getEmpresas() { return empresas; }
    public long getAvisos() { return avisos; }
}
