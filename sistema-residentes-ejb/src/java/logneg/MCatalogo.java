package logneg;

import dao.CatalogoFacade;
import modelo.Catalogo;
import java.util.*;
import javax.ejb.*;

@Stateless
@LocalBean
public class MCatalogo {

    @EJB
    private CatalogoFacade dao;

    public List<String> consultar(String categoria) {
        List<String> valores = new ArrayList<>();
        for (Catalogo c : dao.findAll()) {
            if (categoria.equals(c.getCategoria())) {
                valores.add(c.getValor());
            }
        }
        Collections.sort(valores);
        return valores;
    }

    public void validar(String categoria, String valor) {
        if (valor == null || !consultar(categoria).contains(valor)) {
            throw new IllegalArgumentException("Selecciona un valor válido para " + categoria + ".");
        }
    }

    public void agregar(String categoria, String valor) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El valor no puede estar vacío.");
        }
        for (String existente : consultar(categoria)) {
            if (existente.equalsIgnoreCase(limpio)) {
                return;
            }
        }
        Catalogo c = new Catalogo();
        c.setCategoria(categoria);
        c.setValor(limpio);
        dao.create(c);
    }
}
