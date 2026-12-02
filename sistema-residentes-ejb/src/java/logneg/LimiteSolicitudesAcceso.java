package logneg;

import java.util.*;
import javax.ejb.*;

/**
 * Límite adicional por IP, sin registrar correos ni códigos. Los límites por
 * cuenta se guardan en TokenAcceso.
 */
@Singleton
@Lock(LockType.WRITE)
public class LimiteSolicitudesAcceso {

    private final Map<String, Deque<Long>> solicitudes = new LinkedHashMap<>();

    public boolean permitir(String origen) {
        long ahora = System.currentTimeMillis();
        solicitudes.entrySet().removeIf(e -> e.getValue().isEmpty() || ahora - e.getValue().peekLast() >= 600000L);
        if (!solicitudes.containsKey(origen) && solicitudes.size() >= 5000) {
            solicitudes.remove(solicitudes.keySet().iterator().next());
        }
        Deque<Long> fechas = solicitudes.computeIfAbsent(origen, k -> new ArrayDeque<>());
        while (!fechas.isEmpty() && ahora - fechas.peekFirst() >= 600000L) {
            fechas.removeFirst();
        }
        if (fechas.size() >= 30) {
            return false;
        }
        fechas.addLast(ahora);
        return true;
    }
}
