package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.models.enums.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAlgoritmoConsensoService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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
        String finalUrl = agregadorUrl + coleccionUrl;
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
        ColeccionDTO coleccionDTO = this.webApiCallerService.getPublic(agregadorUrl + coleccionUrl + "/" + id, ColeccionDTO.class);
        return this.calcularCampos(List.of(coleccionDTO)).get(0); // Siemopre populo el primero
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


    @Override
    public Void eliminarColeccion(Long idColeccion){
        return this.webApiCallerService.delete(agregadorUrl + coleccionUrl + "/" + idColeccion);
    }

    @Override
    public ColeccionDTO modificarColeccion(ColeccionDTO updated, ColeccionDTO base) {
        ColeccionDTO coleccionNormalizada = this.normalizarColeccion(updated, base);
        return this.webApiCallerService.patch(agregadorUrl + coleccionUrl + "/" + coleccionNormalizada.getId(), coleccionNormalizada, ColeccionDTO.class);
    }

    private ColeccionDTO normalizarColeccion(ColeccionDTO updated, ColeccionDTO base) {

        if (base == null) return updated;
        if (updated == null) return base;

        ColeccionDTO res = new ColeccionDTO();

        res.setId(base.getId());

        res.setTitulo(
                isNullOrEmpty(updated.getTitulo())
                        ? base.getTitulo()
                        : updated.getTitulo()
        );

        res.setDescripcion(
                isNullOrEmpty(updated.getDescripcion())
                        ? base.getDescripcion()
                        : updated.getDescripcion()
        );

        res.setAlgoritmoConsenso(
                isNullOrEmpty(updated.getAlgoritmoConsenso())
                        ? base.getAlgoritmoConsenso()
                        : updated.getAlgoritmoConsenso()
        );

        res.setImagen(
                isNullOrEmpty(updated.getImagen())
                        ? base.getImagen()
                        : updated.getImagen()
        );

        res.setCategoria(
                isNullOrEmpty(updated.getCategoria())
                        ? base.getCategoria()
                        : updated.getCategoria()
        );

        res.setUbicacionesJson(
                isNullOrEmpty(updated.getUbicacionesJson())
                        ? base.getUbicacionesJson()
                        : updated.getUbicacionesJson()
        );


        res.setFuentes(
                mergeFuentes(updated.getFuentes(), base.getFuentes())
        );

        res.setHechosPorColeccion(
                updated.getHechosPorColeccion() == null
                        ? base.getHechosPorColeccion()
                        : updated.getHechosPorColeccion()
        );

        res.setCriterioDePertenencia(
                updated.getCriterioDePertenencia() == null
                        ? base.getCriterioDePertenencia()
                        : updated.getCriterioDePertenencia()
        );

        res.setFuentesIds(
                updated.getFuentesIds() == null
                        ? base.getFuentesIds()
                        : updated.getFuentesIds()
        );

        // === CAMPOS CALCULADOS ===
        res.setCantidadHechos(
                updated.getCantidadHechos() == null
                        ? base.getCantidadHechos()
                        : updated.getCantidadHechos()
        );

        res.setCantidadFuentes(
                updated.getCantidadFuentes() == null
                        ? base.getCantidadFuentes()
                        : updated.getCantidadFuentes()
        );

        res.setCantidadCriterios(
                updated.getCantidadCriterios() == null
                        ? base.getCantidadCriterios()
                        : updated.getCantidadCriterios()
        );

        res.setFechaCreacion(base.getFechaCreacion()); // no se modifica

        res.setFechaModificacion(
                isNullOrEmpty(updated.getFechaModificacion())
                        ? base.getFechaModificacion()
                        : updated.getFechaModificacion()
        );

        return res;

    }

    private List<FuenteOutputAgregador> mergeFuentes(List<FuenteOutputAgregador> updated, List<FuenteOutputAgregador> base) {
        if (base == null && updated == null) return null;
        if (base == null) return updated;
        if (updated == null) return base;

        List<FuenteOutputAgregador> result = new ArrayList<>();
        result.addAll(base);
        result.addAll(updated); // CONCATENAR
        return result;
    }

    // Misma función auxiliar que ya usás:
    private boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
