package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl.HttpAgregadorColeccionesAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterColecciones;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class GestorColecciones implements IGestor {
    private IAdapterColecciones adapterColecciones;
    private List<Coleccion> colecciones;

    public GestorColecciones() {
        this.colecciones = new ArrayList<>();
        this.adapterColecciones = HttpAgregadorColeccionesAdapter.getInstance();
    }

    public void findAll() {
        List<Coleccion> colecciones = adapterColecciones.getColecciones();
        this.colecciones.addAll(colecciones);
    }
}
