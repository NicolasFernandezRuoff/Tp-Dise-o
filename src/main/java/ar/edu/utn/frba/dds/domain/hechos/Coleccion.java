package ar.edu.utn.frba.dds.domain.hechos;

import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioDePertenencia;
// import ar.edu.utn.frba.dds.domain.criterioDePertenencia.GrupoDeCriterios;
import ar.edu.utn.frba.dds.domain.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.domain.fuentes.Fuente;
import ar.edu.utn.frba.dds.domain.personas.Administrador;
import ar.edu.utn.frba.dds.domain.validadores.Validador;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Coleccion {

    private final String titulo;
    @Setter
    private String descripcion;
    // private final GrupoDeCriterios grupoCriterios;

    private CriterioDePertenencia criterioDePertenencia;

    private final Administrador admistrador;
    private List<Fuente> fuentes;

    public Coleccion(String titulo, CriterioDePertenencia criterioDePertenencia, Administrador administrador) throws ObjetoNoNuloException {
        //Validador.esNoNulo(Coleccion.class, titulo, criterioDePertenencia);
        this.titulo = titulo;
        this.admistrador = administrador;
        this.criterioDePertenencia = criterioDePertenencia;
        fuentes = new ArrayList<>();
    }

    public void agregarFuente(Fuente fuente) {
        fuentes.add(fuente);
    }

    public List<Hecho> obtenerHechosDeFuente() {
        final List<Hecho> hechos = fuentes.stream().flatMap(fuente -> fuente.obtenerHechos().stream()).toList();
        return hechos.stream().filter(hecho -> hechoCumpleCriterio(hecho)).toList();
    }

    private boolean hechoCumpleCriterio(Hecho hecho) {
        return criterioDePertenencia.cumpleCriterio(hecho);
    }

    public List<Hecho> filtrarHechosPor(CriterioDePertenencia filtro){
        return this.obtenerHechosDeFuente().stream().filter(hecho -> filtro.cumpleCriterio(hecho)).toList();
    }

    public void setCriterioDePertenencia(CriterioDePertenencia criterioDePertenencia) {
        this.criterioDePertenencia = criterioDePertenencia;
    }    

}