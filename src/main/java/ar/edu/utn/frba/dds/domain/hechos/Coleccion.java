package ar.edu.utn.frba.dds.domain.hechos;

import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.domain.fuentes.Fuente;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Coleccion {

    private final String titulo;
    private final String descripcion;
    private List<CriterioDePertenencia> criterios;
    @Setter
    private Fuente fuente;

    public Coleccion(String titulo, String descripcion) {
        if(Objects.isNull(titulo) || Objects.isNull(descripcion))
            throw new IllegalArgumentException("Entrada de datos inválida");

        this.titulo = titulo;
        this.descripcion = descripcion;
        criterios = new ArrayList<>();
          }

    public void agregarCriterioDePertenencia(CriterioDePertenencia criterio) {
        criterios.add(criterio);
    }

    public List<Hecho> obtenerHechosDeFuente() {
        final List<Hecho> hechos = fuente.obtenerHechos();
        return hechos.stream().filter(hecho -> hechoCumpleTodoCriterio(hecho)).toList();
    }

    private boolean hechoCumpleTodoCriterio(Hecho hecho) {
        return criterios.stream().allMatch(criterio -> criterio.cumpleCriterio(hecho));
    }

    public List<Hecho> filtrarHechosPor(CriterioDePertenencia criterioDePertenencia){
        return this.obtenerHechosDeFuente().stream().filter(hecho -> criterioDePertenencia.cumpleCriterio(hecho)).toList();
    }

    public Hecho devolverPrimerHecho(List<Hecho> hechos) {
        return hechos.get(0);
    }
}