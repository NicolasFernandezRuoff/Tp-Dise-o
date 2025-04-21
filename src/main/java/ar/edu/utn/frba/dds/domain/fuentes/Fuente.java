package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public abstract class Fuente {
    public abstract List<Hecho> obtenerHechos();

    protected List<String> hechosEliminados = new ArrayList<>();

    public void agregarAListaDeEliminados(String titulo){
        hechosEliminados.add(titulo);
    }




}