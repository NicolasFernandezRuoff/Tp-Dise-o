package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.personas.Visitante;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.CaracteresObligatoriosException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class SolicitudDeEliminacion {
    private Long idHecho;
    private String motivoDeEliminacion;
    public static int caracteresMinimos = 500; // Static para test
    private List<CambioDeEstado> cambiosDeEstado;
    private final Long idContribuyente; // Si es nulo es anonimo
    private Long id;

    public SolicitudDeEliminacion(Long idHecho,
                                  String motivoDeEliminacion,
                                  Long idContribuyente) throws CaracteresObligatoriosException {
        if(motivoDeEliminacion.length() < caracteresMinimos)
            throw new CaracteresObligatoriosException(motivoDeEliminacion, caracteresMinimos);
        this.cambiosDeEstado = new ArrayList<>();
        cambiosDeEstado.add(CambioDeEstado.builder().estado(EstadoSolicitud.PENDIENTE).build());
        this.idHecho = idHecho;
        this.motivoDeEliminacion = motivoDeEliminacion;
        this.idContribuyente = idContribuyente;
    }

    public void agregarCambioDeEstado(CambioDeEstado estado) {
        cambiosDeEstado.add(estado);
    }

    public CambioDeEstado estadoReciente(){
        return cambiosDeEstado.get(cambiosDeEstado.size() - 1);
    }
}