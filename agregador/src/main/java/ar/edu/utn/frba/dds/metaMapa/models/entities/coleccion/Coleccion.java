package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioEliminado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
public class Coleccion {

    private String id; // INCREMENTAL (1,1)
    private String titulo; //column
    private String descripcion;  // column, ver que tan largo puede ser
    private CriterioDePertenencia criterioDePertenencia; // Converter
    private CriterioDePertenencia criterioBase = new CriterioEliminado(); // Siempre igual
    private Long idAdmin; // Ya populado? Tabla Admin
    private List<Fuente> fuentes; // OneToMany
    private IAlgoritmoConsenso algoritmoConsenso; // Converter

    public void agregarFuente(Fuente fuente) {
        fuentes.add(fuente);
    }

    public boolean hechoCumpleCriterio(Hecho hecho) {
        return criterioDePertenencia.cumpleCriterio(hecho);
    }

    public void deleteFuente(Fuente fuente) {
        fuentes.removeIf(f -> f.getId().equals(fuente.getId()) && f.getTipoFuente().equals(fuente.getTipoFuente()));
    }
}