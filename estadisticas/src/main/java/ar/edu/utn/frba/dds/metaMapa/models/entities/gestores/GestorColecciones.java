package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterColecciones;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class GestorColecciones implements IGestor {
    private IAdapterColecciones adapterColecciones;
    private List<Coleccion> colecciones;

    public GestorColecciones(IAdapterColecciones adapterColecciones) {
        this.adapterColecciones = adapterColecciones;
    }

    public void findAll() {
        List<Coleccion> colecciones = adapterColecciones.getColecciones();
        this.colecciones.addAll(colecciones);
    }
}
