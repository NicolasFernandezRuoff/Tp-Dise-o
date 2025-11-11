package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteOutputAgregador;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteProxy;
import ar.edu.utn.frba.dds.metaMapa.models.enums.TipoFuente;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IFuenteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;


@Service
public class FuenteService implements IFuenteService {
    private final WebApiCallerService webApiCallerService;
    private final WebClient webClient;
    private final String authUrl;
    private final String fuentesBaseAgregador;
    private final String pathBaseAgregador;
    private final String fuentesBaseEstatica;
    private final String fuentesBaseProxy;
    private final String pathBaseProxy;
    private final String pathBaseEstatica;
    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);


    public FuenteService(WebApiCallerService webApiCallerService,
                          @Value("${fuentes.agregador.url}") String fuenteAgregador,
                          @Value("${agregador.service.url}") String pathBaseAgregador,
                          @Value("${auth.service.url}") String authUrl,
                          @Value("${estatica.service.url}") String pathBaseEstatica,
                          @Value("${fuentes.estatica.url}") String fuentesBaseEstatica,
                          @Value("${proxy.service.url}") String pathBaseProxy,
                          @Value("${fuentes.proxy.url}") String fuentesBaseProxy) {
        this.webApiCallerService = webApiCallerService;
        this.fuentesBaseAgregador = fuenteAgregador;
        this.pathBaseAgregador = pathBaseAgregador;
        this.pathBaseEstatica = pathBaseEstatica;
        this.fuentesBaseProxy = fuentesBaseProxy;
        this.pathBaseProxy = pathBaseProxy;
        this.webClient = WebClient.builder().build();
        this.authUrl = authUrl;
        this.fuentesBaseEstatica = fuentesBaseEstatica;
    }

    @Override
    public Void crearFuente(FuenteDTO fuenteDTO, MultipartFile archivo) {
        FuenteDTO fuentePrincipal;

        if (archivo != null && !archivo.isEmpty()) {
            fuenteDTO.setTipoFuente("ESTATICA");
            fuenteDTO.setPath("/api/estaticas/fuentes");
            fuentePrincipal = crearFuenteEstatica(fuenteDTO, archivo);
        } else {
            fuenteDTO.setTipoFuente("PROXY");
            fuenteDTO.setPath("/api/proxies/fuentes");
            fuentePrincipal = crearFuenteProxy(fuenteDTO);
        }

        return this.crearFuenteAgregador(fuentePrincipal);

    }

    private Void crearFuenteAgregador(FuenteDTO fuenteDTO) {
        FuenteOutputAgregador body = FuenteOutputAgregador.builder()
                .id(fuenteDTO.getIdExterno())
                .tipoFuente(fuenteDTO.getTipoFuente().toUpperCase())
                .path(fuenteDTO.getPath())
                .build();

        String finalUrl = pathBaseAgregador + fuentesBaseAgregador;

        return this.webApiCallerService.post(finalUrl,body,  Void.class);
    }


    private FuenteDTO crearFuenteEstatica(FuenteDTO fuenteDTO, MultipartFile archivo) {
        try {
            System.out.println("===== INICIO crearFuenteEstatica =====");

            // Crear archivo temporal
            Path tempFile = Files.createTempFile("fuente-", archivo.getOriginalFilename());
            Files.copy(archivo.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Archivo temporal creado en: " + tempFile);
            System.out.println("Nombre original: " + archivo.getOriginalFilename());
            System.out.println("Content-Type original: " + archivo.getContentType());
            System.out.println("Tamaño: " + archivo.getSize() + " bytes");

            // Construir el multipart
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("file", new FileSystemResource(tempFile.toFile()))
                    .filename(archivo.getOriginalFilename())
                    .contentType(MediaType.parseMediaType(
                            archivo.getContentType() != null ? archivo.getContentType() : "text/csv"
                    ));
            builder.part("tipoLector", "CSV");

            MultiValueMap<String, HttpEntity<?>> parts = builder.build();

            System.out.println("Partes del multipart:");
            parts.forEach((key, value) -> {
                System.out.println("  - Key: " + key);
                value.forEach(v -> {
                    System.out.println("    → Tipo: " + v.getClass().getSimpleName());
                    System.out.println("    → Headers: " + v.getHeaders());
                    System.out.println("    → Body: " + v.getBody());
                });
            });

            // Armar URL final
            String finalUrl = pathBaseEstatica + fuentesBaseEstatica;
            System.out.println("URL final POST: " + finalUrl);

            // Llamar al servicio
            Long idFuente = webApiCallerService.postMultiPartReactive(finalUrl, (MultiValueMap) parts, Long.class);
            System.out.println("Respuesta del servicio (idFuente): " + idFuente);

            fuenteDTO.setIdExterno(idFuente);

            // Limpiar archivo temporal
            Files.deleteIfExists(tempFile);
            System.out.println("Archivo temporal eliminado correctamente.");

            System.out.println("===== FIN crearFuenteEstatica =====");

            return fuenteDTO;

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Error procesando archivo de fuente: " + e.getMessage(), e);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error creando la fuente estática: " + e.getMessage(), e);
        }
    }

    private FuenteDTO crearFuenteProxy(FuenteDTO fuenteDTO){
        FuenteProxy input = new FuenteProxy();
        input.setTipoFuente(TipoFuente.METAMAPA);
        input.setUrl(fuenteDTO.getPath());
        input.setApiKey(fuenteDTO.getApiKey()); // cuando la tengas, la agregás acá
        String finalUrl = pathBaseProxy + fuentesBaseProxy;

        try {


        Long idFuente = this.webApiCallerService.post(finalUrl,input,  Long.class);
        fuenteDTO.setIdExterno(idFuente);

        } catch (Exception e) {
            System.err.println("Error al crear la fuentes: " + e.getMessage());
            throw new RuntimeException("Error al crear la fuentes en proxy", e);
        }
        return fuenteDTO;

    }

    @Override
    public List<FuenteOutputAgregador> obtenerTodasLasFuentes() {
        String finalUrl = pathBaseAgregador + fuentesBaseAgregador;

        try {
            List<FuenteDTO> fuentes = this.webApiCallerService.getList(finalUrl, FuenteDTO.class);

            List<FuenteOutputAgregador> fuentesMapeadas = fuentes.stream()
                    .map(fuente -> FuenteOutputAgregador.builder()
                            .id(fuente.getId()) // o fuente.getIdExterno() según tu modelo
                            .tipoFuente(fuente.getTipoFuente())
                            .path(fuente.getPath())
                            .idExterno(fuente.getIdExterno())
                            .build())
                    .toList();

            return fuentesMapeadas;

        } catch (Exception e) {
            System.err.println("Error al obtener fuentes: " + e.getMessage());
            throw new RuntimeException("Error al obtener fuentes desde el agregador", e);
        }
    }
}