package ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.personas;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.CampoObligatorioException;
import lombok.Getter;

import java.util.Objects;

@Getter
public class Administrador { // Por TRAZABILIDAD
    private final String nombre;
    private final String apellido;
    private final Integer identificador;

    public Administrador(String nombre, String apellido, Integer identificador) throws CampoObligatorioException{
       if (Objects.isNull(nombre)) {
            throw new CampoObligatorioException(nombre);
       }
        this.identificador = identificador;
        this.apellido = apellido;
        this.nombre = nombre;
    }
}