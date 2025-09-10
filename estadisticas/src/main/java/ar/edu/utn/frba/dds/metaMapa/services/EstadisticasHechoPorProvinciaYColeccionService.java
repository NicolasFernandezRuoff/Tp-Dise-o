package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYColeccionRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstadisticasHechoPorProvinciaYColeccionService {

    private EstadisticaHechosPorProvinciaYColeccionRepository estadisticaHechosPorProvinciaYColeccionRepository;
    //private ColeccionRepository coleccionRepository;

    public EstadisticasHechoPorProvinciaYColeccionService(EstadisticaHechosPorProvinciaYColeccionRepository estadisticaHechosPorProvinciaYColeccionRepository,
                                                          ColeccionRepository coleccionRepository){
        this.estadisticaHechosPorProvinciaYColeccionRepository = estadisticaHechosPorProvinciaYColeccionRepository;
        //this.coleccionRepository = coleccionRepository;
    }

    @Cacheable
    public List<EstadisticasHechosProvinciasColecciones> getEstadisticasPorProvinciaPorColeccion(ColeccionInputDTO coleccion){

        return this.estadisticaHechosPorProvinciaYColeccionRepository.findById(coleccion.getId()).stream().toList();

    }

}
