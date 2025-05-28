package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.CriterioEliminado;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class Coleccion {

    private final String titulo;
    private String descripcion;
    private CriterioDePertenencia criterioDePertenencia;
    private CriterioDePertenencia criterioBase = new CriterioEliminado();
    // private final Administrador administrador;
    @Getter
    private List<FuenteKey> fuentesKeys;

    public Coleccion(String titulo,
                     CriterioDePertenencia criterioDePertenencia) throws ObjetoNoNuloException {
        this.titulo = titulo;
        //this.administrador = administrador;
        this.criterioDePertenencia = criterioDePertenencia.and(criterioBase);
        this.fuentesKeys = new ArrayList<>();
    }


    public Boolean criterioBase(Hecho hecho) {
        return !hecho.isEliminado();
    }

    public void agregarFuente(FuenteKey fuenteKey) {
        fuentesKeys.add(fuenteKey);
    }

    public boolean hechoCumpleCriterio(Hecho hecho) {
        return criterioDePertenencia.cumpleCriterio(hecho);
    }

//    public List<Hecho> filtrarHechosPor(List<Hecho> hechos, CriterioDePertenencia filtro){
//        return hechos().stream().filter(hecho -> filtro.cumpleCriterio(hecho)).toList();
//    }

}