package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ISolicitudesService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service("hechoServiceFixes")
public class HechoService implements IHechoService {
    
    private final WebApiCallerService webApiCallerService;
    private final ISolicitudesService solicitudesService;
    private final Long idFuenteDinamica;
    private final String dinamicaGatewayPath;
    private final String agregacionGatewayPath;

    public HechoService(
            @Value("${APIDinamica.id-fuente}") Long idFuenteDinamica,
            @Value("${gateway.service.url}") String gatewayBaseUrl,
            WebApiCallerService webApiCallerService,
            ISolicitudesService solicitudesService) {
        this.webApiCallerService = webApiCallerService;
        this.solicitudesService = solicitudesService;
        this.idFuenteDinamica = idFuenteDinamica;
        // Las rutas son relativas al gateway base URL
        this.dinamicaGatewayPath = "/api/dinamicas/fuentes";
        this.agregacionGatewayPath = "/api/agregacion";
    }

    @Override
    public void guardarHecho(HechoInputDTO hecho, List<MultipartFile> imagenes, Long idUsuario) {
        System.out.println("=== [HECHO SERVICE FIXES] Guardar Hecho ===");
        hecho.setIdContribuyente(idUsuario);
        
        try {
            String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/hechos";
            webApiCallerService.postMultipart(url, hecho, imagenes, Void.class);
        } catch (Exception e) {
            System.err.println("Error al guardar hecho: " + e.getMessage());
            throw new RuntimeException("Error al guardar hecho: " + e.getMessage(), e);
        }
    }

    @Override
    public List<HechoInputDTO> solicitarHechosPorIdColeccion(Long idColeccion, FiltrosAgregadorDTO filtrosDTO) {
        String modoPath = filtrosDTO.getModoCurado() ? "curados" : "irrestrictos";
        
        StringBuilder urlBuilder = new StringBuilder(agregacionGatewayPath);
        urlBuilder.append("/navegacion/colecciones/").append(idColeccion).append("/hechos/").append(modoPath);
        
        final boolean[] firstParam = {true};
        if (filtrosDTO.getCategorias() != null && !filtrosDTO.getCategorias().isEmpty()) {
            urlBuilder.append(firstParam[0] ? "?" : "&");
            firstParam[0] = false;
            filtrosDTO.getCategorias().forEach(c -> urlBuilder.append("categorias=").append(c).append("&"));
            urlBuilder.setLength(urlBuilder.length() - 1);
        }
        
        if (filtrosDTO.getTitulos() != null && !filtrosDTO.getTitulos().isEmpty()) {
            urlBuilder.append(firstParam[0] ? "?" : "&");
            firstParam[0] = false;
            filtrosDTO.getTitulos().forEach(t -> urlBuilder.append("titulos=").append(t).append("&"));
            urlBuilder.setLength(urlBuilder.length() - 1);
        }
        
        if (filtrosDTO.getProvincias() != null && !filtrosDTO.getProvincias().isEmpty()) {
            urlBuilder.append(firstParam[0] ? "?" : "&");
            firstParam[0] = false;
            filtrosDTO.getProvincias().forEach(p -> urlBuilder.append("provincias=").append(p).append("&"));
            urlBuilder.setLength(urlBuilder.length() - 1);
        }
        
        if (filtrosDTO.getMunicipios() != null && !filtrosDTO.getMunicipios().isEmpty()) {
            urlBuilder.append(firstParam[0] ? "?" : "&");
            firstParam[0] = false;
            filtrosDTO.getMunicipios().forEach(m -> urlBuilder.append("municipios=").append(m).append("&"));
            urlBuilder.setLength(urlBuilder.length() - 1);
        }
        
        if (filtrosDTO.getLocalidades() != null && !filtrosDTO.getLocalidades().isEmpty()) {
            urlBuilder.append(firstParam[0] ? "?" : "&");
            firstParam[0] = false;
            filtrosDTO.getLocalidades().forEach(l -> urlBuilder.append("localidades=").append(l).append("&"));
            urlBuilder.setLength(urlBuilder.length() - 1);
        }
        
        if (filtrosDTO.getFuentes() != null && !filtrosDTO.getFuentes().isEmpty()) {
            urlBuilder.append(firstParam[0] ? "?" : "&");
            firstParam[0] = false;
            filtrosDTO.getFuentes().forEach(f -> urlBuilder.append("fuentes=").append(f).append("&"));
            urlBuilder.setLength(urlBuilder.length() - 1);
        }
        
        filtrosDTO.getFechaInicio().filter(f -> !f.isBlank())
                .ifPresent(fi -> {
                    urlBuilder.append(firstParam[0] ? "?" : "&");
                    firstParam[0] = false;
                    urlBuilder.append("fechaInicio=").append(fi);
                });
        
        filtrosDTO.getFechaFin().filter(f -> !f.isBlank())
                .ifPresent(ff -> {
                    urlBuilder.append(firstParam[0] ? "?" : "&");
                    urlBuilder.append("fechaFin=").append(ff);
                });
        
        return webApiCallerService.getList(urlBuilder.toString(), HechoInputDTO.class);
    }

    @Override
    public HechoOutputDTO conseguirHechoPorColeccion(Long idHecho) {
        String url = agregacionGatewayPath + "/navegacion/hechos/" + idHecho;
        return webApiCallerService.get(url, HechoOutputDTO.class);
    }

    @Override
    public List<HechoOutputDTO> obtenerHechosPorContribuyente(Long idContribuyente) {
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/hechos";
        List<HechoOutputDTO> todosHechos = webApiCallerService.getList(url, HechoOutputDTO.class);
        
        if (todosHechos == null) {
            return List.of();
        }
        
        return todosHechos.stream()
                .filter(hecho -> hecho.getIdContribuyente() != null && 
                                hecho.getIdContribuyente().equals(idContribuyente))
                .map(hecho -> {
                    try {
                        List<SolicitudDeEliminacionDTO> solicitudes = solicitudesService.obtenerSolicitudesEliminacion();
                        boolean tieneSolicitud = solicitudes.stream()
                                .anyMatch(s -> s.getIdHecho().equals(hecho.getId()));
                        hecho.setTieneSolicitudEliminacionPendiente(tieneSolicitud);
                    } catch (Exception e) {
                        hecho.setTieneSolicitudEliminacionPendiente(false);
                    }
                    return hecho;
                })
                .toList();
    }

    @Override
    public HechoOutputDTO obtenerHechoPorId(Long idHecho) {
        String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/hechos/" + idHecho;
        return webApiCallerService.get(url, HechoOutputDTO.class);
    }

    @Override
    public void actualizarHecho(Long idHecho, HechoInputDTO hechoActualizado, List<MultipartFile> fotos) {
        try {
            String url = dinamicaGatewayPath + "/" + idFuenteDinamica + "/hechos/" + idHecho;
            webApiCallerService.putMultipart(url, hechoActualizado, fotos, Void.class);
        } catch (Exception e) {
            System.err.println("Error al actualizar hecho: " + e.getMessage());
            throw new RuntimeException("Error al actualizar hecho: " + e.getMessage(), e);
        }
    }
}
