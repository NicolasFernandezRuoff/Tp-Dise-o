package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Setter
@Getter
public class GestorHechos implements IGestor<Hecho> {
    private IAdapterHechos adapterHechos;

    public GestorHechos(IAdapterHechos adapterHechos) {
        this.adapterHechos = adapterHechos;
    }

    public List<Hecho> solicitar() {
        return this.adapterHechos.getHechos();
    }
}
