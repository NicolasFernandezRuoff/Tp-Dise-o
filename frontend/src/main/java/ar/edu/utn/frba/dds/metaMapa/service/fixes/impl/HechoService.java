package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.UbicacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ISolicitudesService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service("hechoServiceFixes")
public class HechoService implements IHechoService {
    
    private final WebClient webClientDinamica;
    private final WebClient webClientAgregador;
    private final ISolicitudesService solicitudesService;
    private final ObjectMapper objectMapper;
    private final Long idFuenteDinamica;

    public HechoService(
            @Value("${APIDinamica.api.base-url}") String baseUrlDinamica,
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregador,
            @Value("${APIDinamica.id-fuente}") Long idFuenteDinamica,
            ISolicitudesService solicitudesService) {
        this.webClientDinamica = WebClient.builder().baseUrl(baseUrlDinamica).build();
        this.webClientAgregador = WebClient.builder().baseUrl(baseUrlAgregador).build();
        this.solicitudesService = solicitudesService;
        this.objectMapper = new ObjectMapper();
        this.idFuenteDinamica = idFuenteDinamica;
    }

    @Override
    public void guardarHecho(HechoInputDTO hecho, List<MultipartFile> imagenes, Long idUsuario) {
        System.out.println("=== [HECHO SERVICE FIXES] Guardar Hecho ===");
        hecho.setIdContribuyente(idUsuario);
        
        try {
            String hechoJson = objectMapper.writeValueAsString(hecho);
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("hecho", hechoJson).contentType(MediaType.APPLICATION_JSON);

            if (imagenes != null && !imagenes.isEmpty()) {
                imagenes.forEach(file -> {
                    try {
                        Path tempFile = Files.createTempFile("upload-", file.getOriginalFilename());
                        Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);
                        builder.part("file", new FileSystemResource(tempFile.toFile()))
                                .filename(file.getOriginalFilename())
                                .contentType(MediaType.parseMediaType(file.getContentType()));
                    } catch (IOException e) {
                        throw new RuntimeException("Error copiando archivo temporal: " + e.getMessage(), e);
                    }
                });
            }

            webClientDinamica.post()
                    .uri("/{idFuente}/hechos", idFuenteDinamica)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(builder.build()))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (Exception e) {
            System.err.println("Error al guardar hecho: " + e.getMessage());
            throw new RuntimeException("Error al guardar hecho: " + e.getMessage(), e);
        }
    }

    @Override
    public List<HechoInputDTO> solicitarHechosPorIdColeccion(Long idColeccion, FiltrosAgregadorDTO filtrosDTO) {
        String modoPath = filtrosDTO.getModoCurado() ? "curados" : "irrestrictos";
        
        return webClientAgregador.get()
                .uri(uriBuilderParam -> {
                    var builder = uriBuilderParam.path("/navegacion/colecciones/{idColeccion}/hechos/" + modoPath);

                    Optional.ofNullable(filtrosDTO.getCategorias())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(c -> builder.queryParam("categorias", c)));

                    Optional.ofNullable(filtrosDTO.getTitulos())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(t -> builder.queryParam("titulos", t)));

                    Optional.ofNullable(filtrosDTO.getProvincias())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(p -> builder.queryParam("provincias", p)));

                    Optional.ofNullable(filtrosDTO.getMunicipios())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(m -> builder.queryParam("municipios", m)));

                    Optional.ofNullable(filtrosDTO.getLocalidades())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(l -> builder.queryParam("localidades", l)));

                    Optional.ofNullable(filtrosDTO.getFuentes())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(f -> builder.queryParam("fuentes", f)));

                    filtrosDTO.getFechaInicio().filter(f -> !f.isBlank())
                            .ifPresent(fi -> builder.queryParam("fechaInicio", fi));
                    filtrosDTO.getFechaFin().filter(f -> !f.isBlank())
                            .ifPresent(ff -> builder.queryParam("fechaFin", ff));

                    return builder.build(idColeccion);
                })
                .retrieve()
                .bodyToFlux(HechoInputDTO.class)
                .collectList()
                .block();
    }

    @Override
    public HechoOutputDTO conseguirHechoPorColeccion(Long idHecho) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.findAndRegisterModules();
        
        String json = webClientAgregador.get()
                .uri("/navegacion/hechos/{idHecho}", idHecho)
                .retrieve()
                .bodyToMono(String.class)
                .block();
        
        if (json == null) {
            throw new RuntimeException("No se recibió respuesta del agregador");
        }
        
        try {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> hechoMap = mapper.readValue(json, java.util.Map.class);
            HechoOutputDTO hecho = new HechoOutputDTO();
            
            if (hechoMap.get("id") != null) {
                Object idObj = hechoMap.get("id");
                if (idObj instanceof Number) {
                    hecho.setId(((Number) idObj).longValue());
                }
            }
            hecho.setTitulo((String) hechoMap.get("titulo"));
            hecho.setDescripcion((String) hechoMap.get("descripcion"));
            
            Object categoriaObj = hechoMap.get("categoria");
            if (categoriaObj != null) {
                if (categoriaObj instanceof java.util.Map) {
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> categoriaMap = (java.util.Map<String, Object>) categoriaObj;
                    String categoriaStr = (String) categoriaMap.get("categoria");
                    hecho.setCategoria(categoriaStr);
                } else if (categoriaObj instanceof String) {
                    hecho.setCategoria((String) categoriaObj);
                }
            }
            
            Object ubicacionObj = hechoMap.get("ubicacion");
            if (ubicacionObj != null && ubicacionObj instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> ubicacionMap = (java.util.Map<String, Object>) ubicacionObj;
                UbicacionDTO ubicacionDTO = new UbicacionDTO();
                
                String calleAltura = (String) ubicacionMap.get("calleAltura");
                if (calleAltura != null && !calleAltura.isEmpty()) {
                    String[] partes = calleAltura.split("\\s+");
                    if (partes.length > 0) {
                        ubicacionDTO.setCalle(partes[0]);
                        if (partes.length > 1) {
                            try {
                                ubicacionDTO.setAltura(Long.parseLong(partes[1]));
                            } catch (NumberFormatException e) {
                                ubicacionDTO.setCalle(calleAltura);
                            }
                        } else {
                            ubicacionDTO.setCalle(calleAltura);
                        }
                    } else {
                        ubicacionDTO.setCalle(calleAltura);
                    }
                }
                
                ubicacionDTO.setLatitud((String) ubicacionMap.get("latitud"));
                ubicacionDTO.setLongitud((String) ubicacionMap.get("longitud"));
                
                Object localidadObj = ubicacionMap.get("localidad");
                if (localidadObj != null && localidadObj instanceof java.util.Map) {
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> localidadMap = (java.util.Map<String, Object>) localidadObj;
                    LocalidadDTO localidadDTO = new LocalidadDTO();
                    localidadDTO.setNombre((String) localidadMap.get("nombre"));
                    ubicacionDTO.setLocalidad(localidadDTO);
                }
                
                hecho.setUbicacion(ubicacionDTO);
            }
            
            Object fechaObj = hechoMap.get("fechaAcontecimiento");
            if (fechaObj != null) {
                if (fechaObj instanceof java.util.List) {
                    @SuppressWarnings("unchecked")
                    java.util.List<Number> fechaArray = (java.util.List<Number>) fechaObj;
                    if (fechaArray.size() >= 3) {
                        java.time.LocalDateTime fecha = java.time.LocalDateTime.of(
                            fechaArray.get(0).intValue(),
                            fechaArray.get(1).intValue(),
                            fechaArray.size() > 2 ? fechaArray.get(2).intValue() : 1,
                            fechaArray.size() > 3 ? fechaArray.get(3).intValue() : 0,
                            fechaArray.size() > 4 ? fechaArray.get(4).intValue() : 0,
                            fechaArray.size() > 5 ? fechaArray.get(5).intValue() : 0
                        );
                        hecho.setFechaAcontecimiento(fecha.toString());
                    } else {
                        hecho.setFechaAcontecimiento(fechaObj.toString());
                    }
                } else {
                    String fechaStr = fechaObj.toString();
                    try {
                        java.time.LocalDateTime fecha = java.time.LocalDateTime.parse(fechaStr);
                        hecho.setFechaAcontecimiento(fecha.toString());
                    } catch (Exception e) {
                        hecho.setFechaAcontecimiento(fechaStr);
                    }
                }
            }
            
            Object idContribObj = hechoMap.get("idContribuyente");
            if (idContribObj != null && idContribObj instanceof Number) {
                hecho.setIdContribuyente(((Number) idContribObj).longValue());
            }
            
            Object multimediaObj = hechoMap.get("multimedia");
            if (multimediaObj instanceof java.util.List) {
                @SuppressWarnings("unchecked")
                List<String> multimedia = (List<String>) multimediaObj;
                hecho.setMultimedia(multimedia);
            }
            
            Object eliminadoObj = hechoMap.get("eliminado");
            if (eliminadoObj instanceof Boolean) {
                hecho.setEliminado((Boolean) eliminadoObj);
            }
            
            return hecho;
        } catch (Exception e) {
            System.err.println("Error deserializando JSON del agregador: " + e.getMessage());
            throw new RuntimeException("Error deserializando JSON del agregador", e);
        }
    }

    @Override
    public List<HechoOutputDTO> obtenerHechosPorContribuyente(Long idContribuyente) {
        List<HechoOutputDTO> hechos = webClientDinamica.get()
                .uri("/{idFuente}/hechos", idFuenteDinamica)
                .retrieve()
                .bodyToFlux(HechoOutputDTO.class)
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
                .collectList()
                .block();
        
        return hechos != null ? hechos : List.of();
    }

    @Override
    public HechoOutputDTO obtenerHechoPorId(Long idHecho) {
        return webClientDinamica.get()
                .uri("/{idFuente}/hechos/{idHecho}", idFuenteDinamica, idHecho)
                .retrieve()
                .bodyToMono(HechoOutputDTO.class)
                .block();
    }

    @Override
    public void actualizarHecho(Long idHecho, HechoInputDTO hechoActualizado, List<MultipartFile> fotos) {
        try {
            String hechoJson = objectMapper.writeValueAsString(hechoActualizado);
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("hecho", hechoJson).contentType(MediaType.APPLICATION_JSON);

            if (fotos != null && !fotos.isEmpty()) {
                fotos.forEach(file -> {
                    try {
                        Path tempFile = Files.createTempFile("upload-", file.getOriginalFilename());
                        Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);
                        builder.part("file", new FileSystemResource(tempFile.toFile()))
                                .filename(file.getOriginalFilename())
                                .contentType(MediaType.parseMediaType(file.getContentType()));
                    } catch (IOException e) {
                        throw new RuntimeException("Error copiando archivo temporal: " + e.getMessage(), e);
                    }
                });
            }

            webClientDinamica.put()
                    .uri("/{idFuente}/hechos/{idHecho}", idFuenteDinamica, idHecho)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(builder.build()))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (Exception e) {
            System.err.println("Error al actualizar hecho: " + e.getMessage());
            throw new RuntimeException("Error al actualizar hecho: " + e.getMessage(), e);
        }
    }
}
