package ar.edu.utn.frba.dds.metaMapa.models.repositories.converters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.DinamicaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.EstaticaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.ProxyAdapter;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AdapterConverter implements AttributeConverter<FuenteHechosAdapter, String> {

    @Override
    public String convertToDatabaseColumn(FuenteHechosAdapter adapter) {
        if (adapter instanceof EstaticaAdapter) return "ADAPTER_ESTATICA";
        if (adapter instanceof DinamicaAdapter) return "ADAPTER_DINAMICA";
        if (adapter instanceof ProxyAdapter) return "ADAPTER_PROXY";
        return null;
    }

    @Override
    public FuenteHechosAdapter convertToEntityAttribute(String dbData) {
        return switch (dbData) {
            case "ADAPTER_ESTATICA" -> EstaticaAdapter.getInstance();
            case "ADAPTER_DINAMICA" -> DinamicaAdapter.getInstance();
            case "ADAPTER_PROXY" -> ProxyAdapter.getInstance();
            default -> null;
        };
    }
}
