package ar.edu.utn.frba.dds.domain.criterioDePertenencia;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;

import java.util.ArrayList;
import java.util.List;

public class GrupoDeCriterios {
    private final String nombreGrupoDeCriterios;
    private final List<CriterioDePertenencia> criterios;

    public GrupoDeCriterios(String nombreGrupoDeCriterios) {
        this.nombreGrupoDeCriterios = nombreGrupoDeCriterios;
        criterios = new ArrayList<CriterioDePertenencia>();
    }

    public void agregarCriterioDePertenencia(CriterioDePertenencia criterioDePertenencia) {
        criterios.add(criterioDePertenencia);
    }

    public boolean hechoCumpleCriterios(Hecho hecho) {
        return criterios.stream().allMatch(criterio -> criterio.cumpleCriterio(hecho));
    }

}