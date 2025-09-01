package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.DinamicaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.EstaticaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.ProxyAdapter;

public class FuenteAdapterFactory {
    public static FuenteHechosAdapter createAdapter(Fuente fuente) {
        return switch (fuente.getTipoFuente()) {
            case PROXY -> new ProxyAdapter(fuente.getBaseUrl(), fuente.getURIString());
            case DINAMICA -> new DinamicaAdapter(fuente.getBaseUrl(), fuente.getURIString());
            case ESTATICA -> new EstaticaAdapter(fuente.getBaseUrl(), fuente.getURIString());
            default -> throw new IllegalArgumentException("No existe tal tipo de fuente para crear un adapter!");
        };
    }
}
