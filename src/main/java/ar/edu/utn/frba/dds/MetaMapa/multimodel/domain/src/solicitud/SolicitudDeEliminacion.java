package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.solicitud;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.CaracteresObligatoriosException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Hecho;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.personas.Contribuyente;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.validadores.Validador;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;


@Getter
public class SolicitudDeEliminacion {
    private final Hecho hecho;
    private final String motivoDeEliminacion;
    @Setter
    private static int caracteresMinimos = 500; // Static para test
    private List<CambioDeEstado> cambiosDeEstado;
    private final Contribuyente contribuyente;

    public SolicitudDeEliminacion(Hecho hecho, String motivoDeEliminacion, Contribuyente contribuyente)
            throws ObjetoNoNuloException, CaracteresObligatoriosException {

        Validador.esNoNulo(SolicitudDeEliminacion.class, hecho, motivoDeEliminacion);

        if(motivoDeEliminacion.length() < caracteresMinimos) // ToDo: delegar a validador
            throw new CaracteresObligatoriosException(motivoDeEliminacion, caracteresMinimos);
        this.cambiosDeEstado = new ArrayList<>();
        cambiosDeEstado.add(CambioDeEstado.builder().estado(EstadoSolicitud.PENDIENTE).build());
        this.hecho = hecho;
        this.motivoDeEliminacion = motivoDeEliminacion;
        this.contribuyente = contribuyente;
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