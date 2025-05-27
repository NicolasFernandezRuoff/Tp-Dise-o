package ar.edu.utn.frba.dds.metamapa.hechos;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.validadores.Validador;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;


public class Categoria {
    private final String descripcion;

    @JsonCreator // Le indicamos al bodyToFlux que acá deserealice la Categoria que recibimos en el JSON
    public Categoria(String descripcion) {
        this.descripcion = descripcion;
    }

    @JsonValue // Y que use este getter
    public String getDescripcion() {
        return descripcion;
    }

}
