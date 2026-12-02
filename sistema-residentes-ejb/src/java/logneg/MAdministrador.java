/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/J2EE/EJB30/StatelessEjbClass.java to edit this template
 */
package logneg;

import dao.AdministradorFacade;
import dao.EventoFacade;
import dao.EmpresaFacade;
import dao.NotificacionFacade;
import dao.EgresadoFacade;
import dao.MensajeFacade;
import dao.VacanteFacade;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.LocalBean;
import modelo.Administrador;

/**
 *
 * @author jesusmn
 */
@Stateless
@LocalBean
public class MAdministrador {

    @EJB
    private AdministradorFacade administradorFacade;

    @EJB
    private VacanteFacade vacanteFacade;

    @EJB
    private EgresadoFacade egresadoFacade;

    @EJB
    private MensajeFacade mensajeFacade;

    @EJB
    private EmpresaFacade empresas;
    @EJB
    private NotificacionFacade notificaciones;
    @EJB
    private EventoFacade eventos;

    public ResumenDashboard consultarResumen() {
        return new ResumenDashboard(vacanteFacade.count(), egresadoFacade.count(),
                mensajeFacade.count(), administradorFacade.count(), eventos.count(),
                empresas.count(), notificaciones.contarAvisos(), vacanteFacade.contarPorModalidad());
    }

    public List<Administrador> getAdministrador() {
        return (List<Administrador>) administradorFacade.findAll();
    }
}
