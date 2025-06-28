package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IFuenteAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.DinamicaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.EstaticaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.ProxyAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;

public class FuenteAdapterFactory {
    public static IFuenteAdapter getAdapter(OrigenHecho tipoFuente) {
        return switch (tipoFuente) {
            case PROXY -> new ProxyAdapter();
            case DINAMICA -> new DinamicaAdapter();
            case ESTATICA -> new EstaticaAdapter();
            default -> throw new IllegalArgumentException("No existe tal tipo de fuente para crear un adapter!");
        };
    }
}
