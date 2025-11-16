package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteOutputAgregador;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteProxy;
import ar.edu.utn.frba.dds.metaMapa.models.enums.TipoFuente;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IFuenteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Service
public class FuenteService implements IFuenteService {
    private final WebApiCallerService webApiCallerService;
    private final String baseUrlEstatica;
    private final String baseUrlAgregador;
    private final String baseUrlProxy;

    public FuenteService(
            WebApiCallerService webApiCallerService,
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregador,
            @Value("${APIEstatica.api.base-url}") String baseUrlEstatica,
            @Value("${APIProxy.api.base-url}") String baseUrlProxy
    ) {
        this.webApiCallerService = webApiCallerService;
        this.baseUrlEstatica = baseUrlEstatica;
        this.baseUrlAgregador = baseUrlAgregador;
        this.baseUrlProxy = baseUrlProxy;
    }

    @Override
    public void crearFuente(FuenteDTO fuenteDTO, MultipartFile archivo) {
        FuenteDTO fuenteCreada;

        if (archivo != null && !archivo.isEmpty()) {
            fuenteDTO.setTipoFuente("ESTATICA");
            fuenteDTO.setPath("/api/estaticas/fuentes");
            fuenteCreada = crearFuenteEstatica(fuenteDTO, archivo);
        } else {
            fuenteDTO.setTipoFuente("PROXY");
            fuenteDTO.setPath("/api/proxies/fuentes");
            fuenteCreada = crearFuenteProxy(fuenteDTO);
        }

        crearFuenteAgregador(fuenteCreada);
    }

    private FuenteDTO crearFuenteEstatica(FuenteDTO fuenteDTO, MultipartFile archivo) {
        try {
            // Crear mapa de partes para multipart
            Map<String, Object> parts = new HashMap<>();
            parts.put("file", archivo);
            parts.put("tipoLector", "CSV");

            // Llamar a la API estática usando WebApiCallerService
            Long idFuente = webApiCallerService.postMultipartFlexible(
                    baseUrlEstatica + "/path",
                    parts,
                    Long.class
            );

            fuenteDTO.setIdExterno(idFuente);
            return fuenteDTO;
        } catch (Exception e) {
            throw new RuntimeException("Error al crear fuente estática: " + e.getMessage(), e);
        }
    }

    private FuenteDTO crearFuenteProxy(FuenteDTO fuenteDTO) {
        FuenteProxy input = new FuenteProxy();
        input.setTipoFuente(TipoFuente.METAMAPA);
        input.setUrl(fuenteDTO.getPath());
        input.setApiKey(fuenteDTO.getApiKey());

        Long idFuente = webApiCallerService.post(baseUrlProxy, input, Long.class);
        fuenteDTO.setIdExterno(idFuente);
        return fuenteDTO;
    }

    private void crearFuenteAgregador(FuenteDTO fuenteDTO) {
        FuenteOutputAgregador body = FuenteOutputAgregador.builder()
                .id(fuenteDTO.getIdExterno())
                .tipoFuente(fuenteDTO.getTipoFuente().toUpperCase())
                .path(fuenteDTO.getPath())
                .build();

        webApiCallerService.post(baseUrlAgregador + "/fuentes", body, Void.class);
    }
}
