package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class GestorHechos {
    private IAdapterHechos adapterHechos;

    public GestorHechos(IAdapterHechos adapterHechos) {
        this.adapterHechos = adapterHechos;
    }

    public List<Hecho> getHechos() {
        return this.adapterHechos.getHechos();
    }
}
