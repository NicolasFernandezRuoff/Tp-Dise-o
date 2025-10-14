package ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.solicitudes.EstadisticasSolicitudesSpam;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaSolicitudesSpamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

@Service
public class EstadisticasSolicitudesSpamService {

    @Autowired
    private EstadisticaSolicitudesSpamRepository solicitudesSpamRepository;

    public EstadisticasSolicitudesSpam getEstadisticasSolicitudes() {
        // return this.solicitudesSpamRepository.findAll().getLast();
        return null;
    }
}
