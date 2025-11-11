package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IHechoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;


@Service
public class HechoService implements IHechoService {
    private final WebApiCallerService webApiCallerService;
    private final String baseUrlHecho;
    private final String dinamicaBaseUrl;

    public HechoService(
            @Value("${dinamica.service.url}") String dinamicaUrl,
            @Value("${hechos.url}") String baseUrl,
            WebApiCallerService webApiCallerService) {
        this.webApiCallerService = webApiCallerService;
        this.baseUrlHecho = baseUrl;
        this.dinamicaBaseUrl = dinamicaUrl;
    }

    @Override
    public void guardarHecho(HechoInputDTO hecho, List<MultipartFile> imagenes, Long idUsuario) {
        ObjectMapper mapper = new ObjectMapper();
        hecho.setIdContribuyente(idUsuario);

        try {
            String hechoJson = mapper.writeValueAsString(hecho);

            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("hecho", hechoJson).contentType(MediaType.APPLICATION_JSON);

            if (imagenes != null && !imagenes.isEmpty()) {
                for (MultipartFile file : imagenes) {
                    // Copiar archivo temporalmente
                    Path tempFile = Files.createTempFile("upload-", file.getOriginalFilename());
                    Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

                    builder.part("file", new FileSystemResource(tempFile.toFile()))
                            .filename(file.getOriginalFilename())
                            .contentType(MediaType.parseMediaType(file.getContentType()));
                }
            }

            MultiValueMap<String, Object> parts = (MultiValueMap<String, Object>)(Object) builder.build();


            String finalUrl = dinamicaBaseUrl + baseUrlHecho;

            webApiCallerService.postMultiPartReactive(finalUrl, parts, Void.class);

        } catch (IOException e) {
            throw new RuntimeException("Error al procesar el hecho o archivos: " + e.getMessage(), e);
        }
    }
}