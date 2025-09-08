package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterColecciones;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class GestorColecciones {
    private IAdapterColecciones adapterColecciones;

    public GestorColecciones(IAdapterColecciones adapterColecciones) {
        this.adapterColecciones = adapterColecciones;
    }

    public List<Coleccion> obtenerColecciones() {
        return this.adapterColecciones.getColecciones();
    }
}
