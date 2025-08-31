package ar.edu.utn.frba.dds.metaMapa.models.fuente;

import ar.edu.utn.frba.dds.metaMapa.models.adapters.apis.Adapter;
import ar.edu.utn.frba.dds.metaMapa.models.adapters.apis.CatedraAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.adapters.apis.MetaMapaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.adapters.pushBase.IPushBaseAdapter;
import lombok.Getter;

@Getter
public class Fuente {
    private Adapter adapter;
    private IPushBaseAdapter pushBaseAdapter;
    private TipoFuente tipoFuente;
    private String url;
    private String apiKey;
    private Long fuenteId;


    public Fuente(Long fuenteId, TipoFuente tipoFuente, String url, String apiKey, IPushBaseAdapter pushBaseAdapter) {
        this.fuenteId = fuenteId;
        this.tipoFuente = tipoFuente;
        this.url = url;
        this.apiKey = apiKey;
        this.adapter = this.generarAdapter();
        this.pushBaseAdapter = pushBaseAdapter;
    }

    private Adapter generarAdapter() {
        switch (this.tipoFuente) {
            case CATEDRA -> {
                return new CatedraAdapter(this.url, this.apiKey);
            }
            case METAMAPA -> {
                return new MetaMapaAdapter(this.url, this.apiKey);
            }
            default -> throw new IllegalArgumentException("TipoFuente no soportado: " + this.tipoFuente);
        }
    }

}
