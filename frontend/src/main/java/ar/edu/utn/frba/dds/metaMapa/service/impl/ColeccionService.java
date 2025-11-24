package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAlgoritmoConsensoService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ColeccionService implements IColeccionService {
    private final IAlgoritmoConsensoService algoritmoDeConsensoService;
    private final WebApiCallerService webApiCallerService;
    private final String agregadorUrl;
    private final String coleccionUrl;
    private final String navegacionUrl;
    private final IHechoService hechoService;

    public ColeccionService(IAlgoritmoConsensoService algoritmoDeConsensoService,
                            WebApiCallerService webApiCallerService,
                            IHechoService hechoService,
                            @Value("${agregador.service.url}") String agregadorUrl,
                            @Value("${coleccion.url}") String coleccionUrl,
                            @Value("${navegacion.url}") String navegacionUrl) {
        this.hechoService = hechoService;
        this.algoritmoDeConsensoService = algoritmoDeConsensoService;
        this.webApiCallerService = webApiCallerService;
        this.agregadorUrl = agregadorUrl;
        this.coleccionUrl = coleccionUrl;
        this.navegacionUrl = navegacionUrl;
    }

    @Override
    public List<ColeccionDTO> buscarTodas(FiltrosAgregadorDTO filtros) {
        String finalUrl = agregadorUrl + navegacionUrl;
        List<ColeccionDTO> colecciones = this.webApiCallerService.getListPublic(finalUrl, ColeccionDTO.class);
        return this.calcularCampos(colecciones);
    }

    private List<ColeccionDTO> calcularCampos(List<ColeccionDTO> colecciones) {
        for (ColeccionDTO c : colecciones) {
            c.setHechosPorColeccion(hechoService.solicitarHechosPorIdColeccion(c.getId(), new FiltrosAgregadorDTO()));
            c.setCantidadHechos(c.getHechosPorColeccion().size());
            c.setCantidadFuentes(c.getFuentes().size());
            c.setCantidadCriterios(c.getCriterioDePertenencia() == null ? 0 : c.getCriterioDePertenencia().size());

            // Agregop imagen principal
            c.setImagen( c.getHechosPorColeccion().stream()
                            .filter(h -> h.getMultimedia() != null && !h.getMultimedia().isEmpty())
                            .map(h -> h.getMultimedia().get(0))
                            .findFirst()
                            .orElse(null)
            );

        }


        return colecciones;
    }

    @Override
    public ColeccionDTO crearColeccion(ColeccionDTO nuevaColeccion) {
        String finalUrl = agregadorUrl + coleccionUrl;
        return this.webApiCallerService.post(finalUrl, nuevaColeccion, ColeccionDTO.class);
    }

    @Override
    public ColeccionDTO obtenerColeccionPorId(Long id) {
        return this.webApiCallerService.get(agregadorUrl + coleccionUrl + "/" + id, ColeccionDTO.class);
    }

    @Override
    public List<HechoOutputDTO> obtenerHechosDe(Long idColeccion, ModoNavegacion modo) {
        String finalUrl = agregadorUrl + navegacionUrl + coleccionUrl + "/" + idColeccion + "/hechos/";
        String modoUrl = switch (modo) {
            case CONSENSUADOS -> "consensuados";
            default -> "irrestrictos";
        };

        return this.webApiCallerService.getListPublic(finalUrl + modoUrl, HechoOutputDTO.class);
    }

    @Override
    public List<AlgoritmoConsensoDTO> obtenerAlgoritmosConsenso() {
        return algoritmoDeConsensoService.getAlgoritmosConsenso();
    }
}
