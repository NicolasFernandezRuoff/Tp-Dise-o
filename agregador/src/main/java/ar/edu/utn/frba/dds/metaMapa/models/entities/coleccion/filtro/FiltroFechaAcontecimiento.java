package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.Filtro;
import java.time.LocalDateTime;


public class FiltroFechaAcontecimiento extends Filtro {

    public FiltroFechaAcontecimiento(LocalDateTime fechaInicial, LocalDateTime fechaFinal) {
        this.fechaInicial = fechaInicial;
        this.fechaFinal = fechaFinal;
    }

    private LocalDateTime fechaInicial;

    private LocalDateTime fechaFinal;

    

    @Override
    public boolean cumpleFiltro(Hecho unHecho) {
        LocalDateTime fechaAcontecimiento = unHecho.getFechaAcontecimiento();
        return fechaAcontecimiento.isAfter(fechaInicial) && fechaAcontecimiento.isBefore(fechaFinal);
    }

    @Override
    public String toTextoLegible() {
        return "Desde: " + fechaInicial + " hasta " + fechaFinal;
    }
}