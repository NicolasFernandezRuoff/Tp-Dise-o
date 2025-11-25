package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteOutputAgregador;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteProxy;
import ar.edu.utn.frba.dds.metaMapa.models.enums.TipoFuente;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IFuenteService;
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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class FuenteService implements IFuenteService {
    private final WebApiCallerService webApiCallerService;
    private final String fuentesBaseAgregador;
    private final String pathBaseAgregador;
    private final String fuentesBaseEstatica;
    private final String fuentesBaseProxy;
    private final String pathBaseProxy;
    private final String pathBaseEstatica;
    private static final Logger log = LoggerFactory.getLogger(FuenteService.class);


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

            // Crear archivo temporal
            Path tempFile = Files.createTempFile("fuente-", archivo.getOriginalFilename());
            Files.copy(archivo.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);


            // Construir el multipart
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("file", new FileSystemResource(tempFile.toFile()))
                    .filename(archivo.getOriginalFilename())
                    .contentType(MediaType.parseMediaType(
                            archivo.getContentType() != null ? archivo.getContentType() : "text/csv"
                    ));
            builder.part("tipoLector", "CSV");

            MultiValueMap<String, HttpEntity<?>> parts = builder.build();

            String finalUrl = pathBaseEstatica + fuentesBaseEstatica;

            Long idFuente = webApiCallerService.postMultiPartReactive(finalUrl, (MultiValueMap) parts, Long.class);

            fuenteDTO.setIdExterno(idFuente);

            Files.deleteIfExists(tempFile);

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
            List<FuenteDTO> fuentes = this.webApiCallerService.getListPublic(finalUrl, FuenteDTO.class);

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

    @Override
    public List<FuenteOutputAgregador> obtenerFuentesSeleccionadas(List<Long> fuentesSeleccionadas){
        System.out.println("Service" + fuentesSeleccionadas);
        List<FuenteOutputAgregador> todasLasFuentes =  this.obtenerTodasLasFuentes();
        List<FuenteOutputAgregador> seleccionadas = todasLasFuentes.stream()
                .filter(f -> fuentesSeleccionadas.contains(f.getId()))
                .collect(Collectors.toList());

        seleccionadas.forEach(f -> f.setId(f.getIdExterno()));
        return seleccionadas;
    }

    @Override
    public List<FuenteOutputAgregador> obtenerFuentesPorColeccion(ColeccionDTO coleccion){
        return this.obtenerTodasLasFuentes().stream().filter(f -> coleccion.getFuentes()
                .stream().map(FuenteOutputAgregador::getId).toList().contains(f.getId())).toList();
    }
}