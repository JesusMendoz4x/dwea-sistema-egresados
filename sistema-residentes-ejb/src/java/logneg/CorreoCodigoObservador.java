package logneg;

import javax.ejb.EJB;
import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;
import javax.enterprise.event.TransactionPhase;

@ApplicationScoped
public class CorreoCodigoObservador {

    @EJB
    private EnvioCodigo envio;

    public void alGuardar(@Observes(during = TransactionPhase.AFTER_SUCCESS) CorreoCodigo evento) {
        envio.enviar(evento);
    }
}
