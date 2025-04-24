package ar.edu.utn.frba.dds.domain.hechos;

import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioDePertenencia;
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
    private final String descripcion;
    private List<CriterioDePertenencia> criterios;
    private Administrador admistrador;
    private List<Fuente> fuentes;

    public Coleccion(String titulo, String descripcion, Administrador administrador) {
        Validador.esNoNulo(Coleccion.class, titulo, descripcion);
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.admistrador = administrador;
        criterios = new ArrayList<>();
        fuentes = new ArrayList<>(); // Incializamos la coleecion sin fuente asociada
    }

    public void agregarCriterioDePertenencia(CriterioDePertenencia criterio) {
        criterios.add(criterio);
    }

    public void agregarFuente(Fuente fuente) {
        fuentes.add(fuente);
    }

    public List<Hecho> obtenerHechosDeFuente() {
        final List<Hecho> hechos = fuentes.stream().flatMap(fuente -> fuente.obtenerHechos().stream()).toList();
        return hechos.stream().filter(hecho -> hechoCumpleTodoCriterio(hecho)).toList();
    }

    private boolean hechoCumpleTodoCriterio(Hecho hecho) {
        return criterios.stream().allMatch(criterio -> criterio.cumpleCriterio(hecho));
    }

    public List<Hecho> filtrarHechosPor(CriterioDePertenencia filtro){
        return this.obtenerHechosDeFuente().stream().filter(hecho -> filtro.cumpleCriterio(hecho)).toList();
    }

}