package logneg;

import dao.*;
import modelo.*;
import java.util.*;
import javax.ejb.*;

@Stateless
@LocalBean
public class MEmpresa {

    @EJB
    private EmpresaFacade dao;
    @EJB
    private MCatalogo catalogos;

    public List<Empresa> consultar() {
        return dao.findAll();
    }

    public void guardar(Empresa dato) {
        dato.setNombre(ValidadorFormulario.textoObligatorio(dato.getNombre(), "Nombre de la empresa", 255));
        if (dato.getSector() == null || !catalogos.consultar("sectoresEmpresa").contains(dato.getSector())) {
            throw new IllegalArgumentException("Selecciona un sector válido.");
        }
        dato.setUbicacion(normalizar(dato.getUbicacion(), 160, "Ubicación"));
        String correo = normalizar(dato.getContacto(), 254, "Correo de contacto");
        ValidadorFormulario.validarCorreo(correo);
        dato.setContacto(correo);
        if (dato.getIdEmpresa() == null) {
            dao.create(dato);
        } else {
            if (dao.find(dato.getIdEmpresa()) == null) {
                throw new IllegalArgumentException("El registro ya no existe.");
            }
            dao.edit(dato);
        }
    }

    private String normalizar(String valor, int limite, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        valor = valor.trim();
        ValidadorFormulario.validarLongitud(valor, campo, limite);
        return valor;
    }

    public void eliminar(Integer id) {
        Empresa existente = id == null ? null : dao.find(id);
        if (existente == null) {
            throw new IllegalArgumentException("Registro inexistente.");
        }
        if (!existente.getVacanteCollection().isEmpty()) {
            throw new IllegalArgumentException("La empresa tiene vacantes; elimina o reasigna sus vacantes primero.");
        }
        dao.remove(existente);
    }
}
