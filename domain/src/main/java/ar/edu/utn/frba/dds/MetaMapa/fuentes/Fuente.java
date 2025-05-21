package ar.edu.utn.frba.dds.MetaMapa.fuentes;

import ar.edu.utn.frba.dds.MetaMapa.fuentes.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import reactor.core.publisher.Mono;

import java.util.List;

public interface Fuente {
    public Mono<List<HechoOutputDTO>> cargarHechos();
    public Mono<List<HechoOutputDTO>> obtenerHechos();
}