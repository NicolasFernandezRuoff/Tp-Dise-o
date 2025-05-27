package ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.CaracteresObligatoriosException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class SolicitudDeEliminacion {
    private Hecho hecho;
    private String motivoDeEliminacion;
    public static int caracteresMinimos = 500; // Static para test
    private List<CambioDeEstado> cambiosDeEstado;
    // private final Contribuyente contribuyente; ToDo: ver contribuyente
    private Long id;

    public SolicitudDeEliminacion(Hecho hecho, String motivoDeEliminacion) throws CaracteresObligatoriosException {
        if(motivoDeEliminacion.length() < caracteresMinimos) // ToDo: delegar a validador
            throw new CaracteresObligatoriosException(motivoDeEliminacion, caracteresMinimos);
        this.cambiosDeEstado = new ArrayList<>();
        cambiosDeEstado.add(CambioDeEstado.builder().estado(EstadoSolicitud.PENDIENTE).build());
        this.hecho = hecho;
        this.motivoDeEliminacion = motivoDeEliminacion;
    }

    public void agregarCambioDeEstado(CambioDeEstado estado) {
        cambiosDeEstado.add(estado);
    }

    public CambioDeEstado estadoReciente(){
        return cambiosDeEstado.get(cambiosDeEstado.size() - 1);
        //Todo: resolver que hace este medoto. actualmente devuelve un objeto "CambioDeEstado", si la intencion
        // es querer mostrar el estado deberiamos agregarle ".getEstado()" por el momento en el test lo puese a mano
    }
}