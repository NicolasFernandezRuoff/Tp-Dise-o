package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl.HttpAgregadorColeccionesAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterColecciones;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Setter
@Getter
public class GestorColecciones implements IGestor<Coleccion> {
    private IAdapterColecciones adapterColecciones;

    public GestorColecciones() {
        this.adapterColecciones = HttpAgregadorColeccionesAdapter.getInstance();
    }

    public List<Coleccion> solicitar() {
        return this.adapterColecciones.getColecciones();
    }
}
