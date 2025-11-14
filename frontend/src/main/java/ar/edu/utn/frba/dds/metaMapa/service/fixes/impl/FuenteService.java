package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteOutputAgregador;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteProxy;
import ar.edu.utn.frba.dds.metaMapa.models.enums.TipoFuente;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IFuenteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class FuenteService implements IFuenteService {
    private final WebApiCallerService webApiCallerService;
    private final RestTemplate restTemplate;
    private final String baseUrlEstatica;
    private final String baseUrlAgregador;
    private final String baseUrlProxy;

    public FuenteService(
            WebApiCallerService webApiCallerService,
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregador,
            @Value("${APIEstatica.api.base-url}") String baseUrlEstatica,
            @Value("${APIProxy.api.base-url}") String baseUrlProxy,
            RestTemplate restTemplate
    ) {
        this.webApiCallerService = webApiCallerService;
        this.restTemplate = restTemplate;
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
            // Crear archivo temporal
            Path tempFile = Files.createTempFile("fuente-", archivo.getOriginalFilename());
            try (FileOutputStream fos = new FileOutputStream(tempFile.toFile())) {
                fos.write(archivo.getBytes());
            }

            // Crear MultiValueMap para multipart
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new FileSystemResource(tempFile.toFile()));
            body.add("tipoLector", "CSV");

            // Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            // Llamar a la API estática
            ResponseEntity<Long> response = restTemplate.postForEntity(
                    baseUrlEstatica + "/path",
                    requestEntity,
                    Long.class
            );

            Long idFuente = response.getBody();
            fuenteDTO.setIdExterno(idFuente);

            // Limpiar archivo temporal
            Files.deleteIfExists(tempFile);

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
