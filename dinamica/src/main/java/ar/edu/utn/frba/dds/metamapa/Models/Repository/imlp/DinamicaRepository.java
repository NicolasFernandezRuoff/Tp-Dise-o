package ar.edu.utn.frba.dds.metamapa.Models.Repository.imlp;

import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.Repository.IDinamicaRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Repository
public class DinamicaRepository implements IDinamicaRepository {
    private List<HechoOutputDTO> hechos;

    public DinamicaRepository() {
        this.hechos = new ArrayList<>();
    }


    @Override
    public Mono<List<HechoOutputDTO>> BuscarHechos(LocalDateTime lastUpdate) {
        return Mono.just(hechos);
    }

    @Override
    public Mono<HechoOutputDTO> buscarPorId(int id) {
        return Mono.justOrEmpty(hechos.stream() //implementacion momentanea hasta que haya una base de datos persistente
                .filter(h -> h.getIdHecho() == id)
                .findFirst());
    }

    @Override
    public Mono<HechoOutputDTO> guardar(HechoOutputDTO hecho) {
        hechos.add(hecho); //implementacion momentanea hasta que haya una base de datos persistente
        return Mono.just(hecho);
    }
}