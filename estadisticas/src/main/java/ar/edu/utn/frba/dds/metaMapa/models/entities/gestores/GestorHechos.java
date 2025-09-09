package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl.HttpAgregadorHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl.HttpAgregadorSolicitudesAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class GestorHechos implements IGestor {
    private IAdapterHechos adapterHechos;
    private List<Hecho> hechos;

    public GestorHechos() {
        this.hechos = new ArrayList<>();
        this.adapterHechos = HttpAgregadorHechosAdapter.getInstance();
    }

    public void findAll() {
        List<Hecho> hechos = this.adapterHechos.getHechos();
        this.hechos.addAll(hechos);
    }
}
