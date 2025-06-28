package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.criterioDePertenencia.CriterioEliminado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.consenso.SinConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Coleccion {

    private final String titulo;
    private String descripcion;
    private CriterioDePertenencia criterioDePertenencia;
    private CriterioDePertenencia criterioBase = new CriterioEliminado();
    // private final Administrador administrador;
    //private List<FuenteKey> fuentesKeys;
    private List<Fuente> fuentes;
    private IAlgoritmoConsenso algoritmoConsenso;
    private String id;

    public Coleccion(String titulo,
                    CriterioDePertenencia criterioDePertenencia) {
        this.titulo = titulo;
        //this.administrador = administrador;
        this.criterioDePertenencia = criterioDePertenencia.and(criterioBase);
        this.fuentesKeys = new ArrayList<>();
        this.algoritmoConsenso = new SinConsenso();
    }

    public Coleccion(String titulo,
                     CriterioDePertenencia criterioDePertenencia,
                     IAlgoritmoConsenso algoritmoConsenso){
        this.titulo = titulo;
        //this.administrador = administrador;
        this.criterioDePertenencia = criterioDePertenencia.and(criterioBase);
        this.fuentesKeys = new ArrayList<>();
        this.algoritmoConsenso = algoritmoConsenso;
    }

    public Boolean criterioBase(Hecho hecho) {
        return !hecho.isEliminado();
    }

    public void agregarFuente(FuenteKey fuenteKey) {
        if (!fuentesKeys.contains(fuenteKey)) {
            fuentesKeys.add(fuenteKey);
        }
    }

    public void quitarFuente(FuenteKey fuenteKey) {
        fuentesKeys.remove(fuenteKey);
    }

    public boolean hechoCumpleCriterio(Hecho hecho) {
        return criterioDePertenencia.cumpleCriterio(hecho);
    }

//    public List<Hecho> filtrarHechosPor(List<Hecho> hechos, CriterioDePertenencia filtro){
//        return hechos().stream().filter(hecho -> filtro.cumpleCriterio(hecho)).toList();
//    }

}