package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.aplicativo.AgregacionConfig;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.DinamicaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.EstaticaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.ProxyAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;

public class FuenteAdapterFactory {
    public static FuenteHechosAdapter createAdapter(Fuente fuente) {
        return switch (fuente.getTipoFuente()) {
            case PROXY -> new ProxyAdapter(AgregacionConfig.getProxyUrl(), fuente.getURIString(), fuente.getLastUpdate());
            case DINAMICA -> new DinamicaAdapter(AgregacionConfig.getDinamicaUrl(), fuente.getURIString(), fuente.getLastUpdate());
            case ESTATICA -> new EstaticaAdapter(AgregacionConfig.getEstaticaUrl(), fuente.getURIString(), fuente.getLastUpdate());
            default -> throw new IllegalArgumentException("No existe tal tipo de fuente para crear un adapter!");
        };
    }
}
