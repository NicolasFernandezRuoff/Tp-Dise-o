package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;

import java.util.List;

public interface IAdapterCategorias extends BasicAdapterInterface {
    List<Categoria> getCategorias();
}
