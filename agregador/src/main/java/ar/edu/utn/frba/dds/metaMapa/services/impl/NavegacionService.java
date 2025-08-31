package ar.edu.utn.frba.dds.metaMapa.services.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.FactoryCriterio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechosProvider;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioCurado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioSmoke;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;

@Service
public class NavegacionService implements INavegacionService {
    private final HechosProvider hechosProvider;

    public NavegacionService(HechosProvider hechosProvider) {
        this.hechosProvider = hechosProvider;
    }

    // ToDo: ver de arreglar logica repetida
    @Override
    public Flux<HechoDTO> findHechosConsensuados(String idColeccion, FiltrosDTO filtros) {
        CriterioDePertenencia criterioConjunto = FactoryCriterio.crear(filtros);
        return this.hechosProvider.findHechosConsensuados(idColeccion)
                .filter(criterioConjunto::cumpleCriterio)
                .map(HechoMapper::toDTO);
    }

    @Override
    public Flux<HechoDTO> findHechosIrrestrictos(String idColeccion, FiltrosDTO filtros) {
        CriterioDePertenencia criterioConjunto = FactoryCriterio.crear(filtros);
        return this.hechosProvider.findAllHechos(idColeccion)
                .flatMapMany(Flux::fromIterable)
                .map(HechoMapper::toDomain)
                .filter(criterioConjunto::cumpleCriterio)
                .map(HechoMapper::toDTO);
    }


}


