package ar.edu.utn.frba.dds.domain.hechos;

import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.domain.fuentes.Fuente;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Coleccion {
    private final Fuente fuente;
    private final String titulo;
    private final String descripcion;
    private List<CriterioDePertenencia> criterios;

    public Coleccion(Fuente fuente, String titulo, String descripcion) {
        if(Objects.isNull(fuente) || Objects.isNull(titulo) || Objects.isNull(descripcion))
            throw new IllegalArgumentException("Entrada de datos inválida");

        this.fuente = fuente;
        this.titulo = titulo;
        this.descripcion = descripcion;
        criterios = new ArrayList<>();
    }

    public void agregarCriterioDePertenencia(CriterioDePertenencia criterio) {
        criterios.add(criterio);
    }
}
