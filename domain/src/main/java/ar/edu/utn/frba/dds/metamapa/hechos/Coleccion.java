package ar.edu.utn.frba.dds.MetaMapa.hechos;

import ar.edu.utn.frba.dds.MetaMapa.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.MetaMapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.hechos.FuenteKey.*;
import lombok.Getter;
import ar.edu.utn.frba.dds.MetaMapa.personas.Administrador;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class Coleccion {

    private final String titulo;
    private final AtomicLong idGenerator = new AtomicLong(1);
    private String descripcion;
    private CriterioDePertenencia criterioDePertenencia;
    private final Administrador administrador;
    @Getter
    private List<FuenteKey> fuentesKeys;

    public Coleccion(String titulo,
                     CriterioDePertenencia criterioDePertenencia,
                     Administrador administrador) throws ObjetoNoNuloException {
        this.titulo = titulo;
        this.administrador = administrador;
        this.criterioDePertenencia = criterioDePertenencia;
        this.fuentesKeys = new ArrayList<>();
    }

    public void agregarFuente(FuenteKey fuenteKey) {
        fuentesKeys.add(fuenteKey);
    }

    public boolean hechoCumpleCriterio(Hecho hecho) {
        return criterioDePertenencia.cumpleCriterio(hecho);
    }

//    public List<Hecho> filtrarHechosPor(CriterioDePertenencia filtro){
//        return hechos().stream().filter(hecho -> filtro.cumpleCriterio(hecho)).toList();
//    }

}