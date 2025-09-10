package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores.ElaboradorEstadisticasHechosPorProvinciaCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores.ElaboradorEstadisticasPorCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores.ElaboradorEstadisticasPorHoraYCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores.ElaboradorEstadisticasPorProvinciaColeccion;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ElaboradorValueObject {
    private final ElaboradorEstadisticasPorCategoria elaboradorPorCategoria;
    private final ElaboradorEstadisticasPorHoraYCategoria elaboradorPorHoraYCategoria;
    private final ElaboradorEstadisticasPorProvinciaColeccion elaboradorPorProvinciaColeccion;
    private final ElaboradorEstadisticasHechosPorProvinciaCategoria elaboradorPorProvinciaCategoria;

    public ElaboradorValueObject() {
        this.elaboradorPorCategoria = new ElaboradorEstadisticasPorCategoria();
        this.elaboradorPorHoraYCategoria = new ElaboradorEstadisticasPorHoraYCategoria();
        this.elaboradorPorProvinciaCategoria = new ElaboradorEstadisticasHechosPorProvinciaCategoria();
        this.elaboradorPorProvinciaColeccion = new ElaboradorEstadisticasPorProvinciaColeccion();
    }
}
