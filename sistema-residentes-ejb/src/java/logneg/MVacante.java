package logneg;

import dao.*;
import modelo.*;
import java.time.ZoneId;
import java.util.*;
import javax.ejb.*;

@Stateless
@LocalBean
public class MVacante {

    public static final ZoneId ZONA_VIGENCIA = ValidadorVacante.ZONA_VIGENCIA;
    public static final List<String> MODALIDADES = ValidadorVacante.MODALIDADES;
    public static final List<String> JORNADAS = ValidadorVacante.JORNADAS;
    @EJB
    private VacanteFacade dao;
    @EJB
    private PublicacionVacanteFacade publicaciones;
    @EJB
    private EmpresaFacade daoEmpresa;
    @EJB
    private UsuarioFacade daoUsuario;
    @EJB
    private MNotificacion notificaciones;

    public List<Vacante> consultar() {
        return dao.consultarConPublicaciones();
    }

    public List<Vacante> consultarVigentesPublicadas() {
        return dao.consultarVigentesPublicadas();
    }

    public List<Empresa> consultarEmpresa() {
        return daoEmpresa.findAll();
    }

    public List<String> sugerirPuestos() {
        return dao.sugerirPuestos();
    }

    public List<Usuario> consultarUsuario() {
        return daoUsuario.findAll();
    }
    public void guardar(Vacante dato, Integer idEmpresa, Integer idUsuario) {
        Empresa refidEmpresa = idEmpresa == null ? null : daoEmpresa.find(idEmpresa);
        if (refidEmpresa == null) {
            throw new IllegalArgumentException("Selecciona un registro existente para empresa.");
        }
        String ubicacion = refidEmpresa.getUbicacion();
        if (ubicacion == null || ubicacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La empresa seleccionada no tiene ubicación. Regístrala en Administración → Empresas antes de guardar la vacante.");
        }
        dato.setUbicacion(ubicacion.trim());
        ValidadorVacante.validarCampos(dato);
        dato.setIdEmpresa(refidEmpresa);
        Usuario refidUsuario = idUsuario == null ? null : daoUsuario.find(idUsuario);
        if (refidUsuario == null) {
            throw new IllegalArgumentException("Selecciona un registro existente para responsable.");
        }
        dato.setIdUsuario(refidUsuario);
        if (dato.getIdVacante() == null) {
            dao.create(dato);
            PublicacionVacante publicacion = new PublicacionVacante();
            publicacion.setIdVacante(dato);
            publicacion.setFechaPublicacion(new Date());
            publicaciones.create(publicacion);
            Collection<PublicacionVacante> lista = dato.getPublicacionVacanteCollection();
            if (lista == null) {
                lista = new ArrayList<>();
                dato.setPublicacionVacanteCollection(lista);
            }
            lista.add(publicacion);
            if (notificaciones != null) {
                notificaciones.registrarAlertaVacante(dato);
            }
        } else {
            if (dao.find(dato.getIdVacante()) == null) {
                throw new IllegalArgumentException("El registro ya no existe.");
            }
            dao.edit(dato);
        }
    }

    public static void validarCondicionesLaborales(Vacante dato) {
        ValidadorVacante.validarCondicionesLaborales(dato);
    }

    public void eliminar(Integer id) {
        Vacante existente = id == null ? null : dao.find(id);
        if (existente == null) {
            throw new IllegalArgumentException("El registro ya no existe.");
        }
        dao.remove(existente);
    }
}
