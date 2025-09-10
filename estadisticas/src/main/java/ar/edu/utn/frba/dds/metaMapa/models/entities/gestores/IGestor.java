package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import java.util.List;

public interface IGestor<T> {
    List<T> solicitar();
}
