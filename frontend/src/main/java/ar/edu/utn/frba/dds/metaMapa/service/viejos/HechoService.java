<<<<<<< HEAD:gestionUsuario/src/main/java/ar/edu/utn/frba/dds/metaMapa/service/impl/HechoService.java
package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.UbicacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.service.ISolicitudesService;
=======
package ar.edu.utn.frba.dds.metaMapa.service.viejos;
/*
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
>>>>>>> Entrega_05:frontend/src/main/java/ar/edu/utn/frba/dds/metaMapa/service/viejos/HechoService.java
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
public class HechoService implements IHechoService {

    private final WebClient webClientDinamica;
    private final WebClient webClientAgregador;
    private final ISolicitudesService solicitudesService;


    public HechoService(
            @Value("${APIDinamica.api.base-url}") String baseUrldinamica,
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregador,
            ISolicitudesService solicitudesService) {
        System.out.println("Base URL: " + baseUrldinamica + "/hechos");
        this.webClientDinamica = WebClient.builder().baseUrl(baseUrldinamica).build();
        this.webClientAgregador = WebClient.builder().baseUrl(baseUrlAgregador).build();
        this.solicitudesService = solicitudesService;
    }

    @Override
    public Mono<Void> guardarHecho(HechoInputDTO hecho, List<MultipartFile> imagenes, Long idUsuario) {
        System.out.println("=== [HECHO SERVICE] Guardar Hecho ===");
        System.out.println("HechoInputDTO: " + hecho);
        System.out.println("ID Usuario: " + idUsuario);
        System.out.println("Cantidad de imágenes: " + (imagenes != null ? imagenes.size() : 0));
        
        ObjectMapper mapper = new ObjectMapper();

        hecho.setIdContribuyente(idUsuario);
        System.out.println("Hecho con idContribuyente seteado: " + hecho.getIdContribuyente());

        return Mono.fromCallable(() -> {
            String hechoJson = mapper.writeValueAsString(hecho);
            System.out.println("Hecho serializado a JSON: " + hechoJson);
            return hechoJson;
        })
                .flatMap(hechoJson -> {
                    MultipartBodyBuilder builder = new MultipartBodyBuilder();
                    builder.part("hecho", hechoJson).contentType(MediaType.APPLICATION_JSON);
                    System.out.println("MultipartBodyBuilder creado con hecho JSON");

                    if (imagenes != null && !imagenes.isEmpty()) {
                        System.out.println("Procesando " + imagenes.size() + " imagen(es)");
                        imagenes.forEach(file -> {
                            try {
                                System.out.println("  - Imagen: " + file.getOriginalFilename() + " (tipo: " + file.getContentType() + ", tamaño: " + file.getSize() + " bytes)");
                                // Copiar archivo temporal a un path seguro
                                Path tempFile = Files.createTempFile("upload-", file.getOriginalFilename());
                                Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

                                builder.part("file", new FileSystemResource(tempFile.toFile()))
                                        .filename(file.getOriginalFilename())
                                        .contentType(MediaType.parseMediaType(file.getContentType()));
                            } catch (IOException e) {
                                System.err.println("Error copiando archivo temporal: " + e.getMessage());
                                throw new RuntimeException("Error copiando archivo temporal: " + e.getMessage(), e);
                            }
                        });
                    } else {
                        System.out.println("No hay imágenes para procesar");
                    }

                    return Mono.just(builder.build());
                })
                .flatMap(parts -> {
                    System.out.println("Enviando POST a /1/hechos en Dinámica");
                    return webClientDinamica.post()
                        .uri("/1/hechos")
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(BodyInserters.fromMultipartData(parts))
                        .retrieve()
                        .bodyToMono(Void.class)
                        .doOnSuccess(v -> System.out.println("✅ [HECHO SERVICE] Hecho creado exitosamente en Dinámica"))
                        .doOnError(err -> {
                            System.err.println("❌ [HECHO SERVICE] Error al crear hecho en Dinámica: " + err.getMessage());
                            err.printStackTrace();
                        });
                })
                .then()
                .doOnSuccess(v -> System.out.println("✅ [HECHO SERVICE] Proceso de guardado completado"))
                .doOnError(err -> System.err.println("❌ [HECHO SERVICE] Error en el proceso de guardado: " + err.getMessage()));
    }




    @Override
    public Flux<HechoInputDTO> solicitarHechosPorIdColeccion(Long idColeccion, FiltrosAgregadorDTO filtrosDTO) {
        String modoPath = filtrosDTO.getModoCurado() ? "curados" : "irrestrictos";
        
        return webClientAgregador.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/navegacion/colecciones/{idColeccion}/hechos/" + modoPath);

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
                .doOnError(e -> System.err.println("Error al solicitar hechos (" + modoPath + "): " + e.getMessage()));

    }

    @Override
    public Mono<HechoOutputDTO> conseguirHechoPorColeccion(Long idHecho) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.findAndRegisterModules(); // Para manejar LocalDateTime
        
        return webClientAgregador.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/navegacion/hechos/{idHecho}")
                        .build(idHecho)
                )
                .retrieve()
                .bodyToMono(String.class)
                .map(json -> {
                    try {
                        java.util.Map<String, Object> hechoMap = mapper.readValue(json, java.util.Map.class);
                        System.out.println("JSON recibido del agregador: " + json);
                        
                        // Convertir Map del JSON a HechoOutputDTO de gestiónUsuario
                        HechoOutputDTO hecho = new HechoOutputDTO();
                        
                        // Extraer campos básicos
                        if (hechoMap.get("id") != null) {
                            Object idObj = hechoMap.get("id");
                            if (idObj instanceof Number) {
                                hecho.setId(((Number) idObj).longValue());
                            }
                        }
                        hecho.setTitulo((String) hechoMap.get("titulo"));
                        hecho.setDescripcion((String) hechoMap.get("descripcion"));
                        
                        // Convertir categoría - puede venir como objeto del agregador o como string de dinámica
                        Object categoriaObj = hechoMap.get("categoria");
                        if (categoriaObj != null) {
                            if (categoriaObj instanceof java.util.Map) {
                                // Viene como objeto del agregador
                                @SuppressWarnings("unchecked")
                                java.util.Map<String, Object> categoriaMap = (java.util.Map<String, Object>) categoriaObj;
                                String categoriaStr = (String) categoriaMap.get("categoria");
                                hecho.setCategoria(categoriaStr);
                            } else if (categoriaObj instanceof String) {
                                // Viene como string de dinámica
                                hecho.setCategoria((String) categoriaObj);
                            }
                        }
                        
                        // Convertir ubicación
                        Object ubicacionObj = hechoMap.get("ubicacion");
                        if (ubicacionObj != null && ubicacionObj instanceof java.util.Map) {
                            @SuppressWarnings("unchecked")
                            java.util.Map<String, Object> ubicacionMap = (java.util.Map<String, Object>) ubicacionObj;
                            UbicacionDTO ubicacionDTO = new UbicacionDTO();
                            
                            // El agregador tiene calleAltura en lugar de calle y altura separados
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
                            
                            // Convertir localidad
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
                        
                        // Convertir fechaAcontecimiento (puede venir como LocalDateTime serializado o como String)
                        Object fechaObj = hechoMap.get("fechaAcontecimiento");
                        if (fechaObj != null) {
                            if (fechaObj instanceof java.util.List) {
                                // Formato ISO-8601 como array [año, mes, día, hora, minuto, segundo]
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
                                // Intentar parsear como String o LocalDateTime
                                String fechaStr = fechaObj.toString();
                                try {
                                    java.time.LocalDateTime fecha = java.time.LocalDateTime.parse(fechaStr);
                                    hecho.setFechaAcontecimiento(fecha.toString());
                                } catch (Exception e) {
                                    hecho.setFechaAcontecimiento(fechaStr);
                                }
                            }
                        }
                        
                        // Otros campos
                        Object fechaAltaObj = hechoMap.get("fechaAlta");
                        if (fechaAltaObj != null) {
                            try {
                                String fechaAltaStr = fechaAltaObj.toString();
                                hecho.setFechaAlta(java.time.LocalDateTime.parse(fechaAltaStr));
                            } catch (Exception e) {
                                // Ignorar error de parsing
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
                        
                        Object updateAtObj = hechoMap.get("updateAt");
                        if (updateAtObj != null) {
                            try {
                                String updateAtStr = updateAtObj.toString();
                                hecho.setUpdateAt(java.time.LocalDateTime.parse(updateAtStr));
                            } catch (Exception e) {
                                // Ignorar error de parsing
                            }
                        }
                        
                        return hecho;
                    } catch (Exception e) {
                        System.err.println("Error deserializando JSON del agregador: " + e.getMessage());
                        e.printStackTrace();
                        throw new RuntimeException("Error deserializando JSON del agregador", e);
                    }
                })
                .doOnError(e -> {
                    System.err.println("Error al solicitar hecho: " + e.getMessage());
                    e.printStackTrace();
                });
    }

    @Override
    public Flux<HechoOutputDTO> obtenerHechosPorContribuyente(Long idContribuyente) {
        return webClientDinamica.get()
                .uri("/1/hechos")
                .retrieve()
                .bodyToFlux(HechoOutputDTO.class)
                .filter(hecho -> hecho.getIdContribuyente() != null && 
                                hecho.getIdContribuyente().equals(idContribuyente))
                .flatMap(hecho -> verificarSolicitudEliminacionPendiente(hecho))
                .doOnError(e -> System.err.println("Error al obtener hechos del contribuyente: " + e.getMessage()));
    }
    
    /**
     * Verifica si un hecho tiene una solicitud de eliminación pendiente
     */
    private Mono<HechoOutputDTO> verificarSolicitudEliminacionPendiente(HechoOutputDTO hecho) {
        return solicitudesService.obtenerSolicitudesEliminacion()
                .filter(solicitud -> solicitud.getIdHecho().equals(hecho.getId()))
                .hasElements()
                .map(tieneSolicitud -> {
                    hecho.setTieneSolicitudEliminacionPendiente(tieneSolicitud);
                    return hecho;
                })
                .defaultIfEmpty(hecho)
                .onErrorResume(error -> {
                    System.err.println("Error verificando solicitud de eliminación para hecho " + hecho.getId() + ": " + error.getMessage());
                    hecho.setTieneSolicitudEliminacionPendiente(false);
                    return Mono.just(hecho);
                });
    }

    @Override
    public Mono<HechoOutputDTO> obtenerHechoPorId(Long idHecho) {
        return webClientDinamica.get()
                .uri("/1/hechos/{idHecho}", idHecho)
                .retrieve()
                .bodyToMono(HechoOutputDTO.class)
                .doOnError(e -> System.err.println("Error al obtener hecho por ID: " + e.getMessage()));
    }

    @Override
    public Mono<Void> actualizarHecho(Long idHecho, HechoInputDTO hechoActualizado, List<MultipartFile> imagenes) {
        ObjectMapper mapper = new ObjectMapper();

        return Mono.fromCallable(() -> mapper.writeValueAsString(hechoActualizado))
                .flatMap(hechoJson -> {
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

                    return Mono.just(builder.build());
                })
                .flatMap(parts -> webClientDinamica.put()
                        .uri("/1/hechos/{idHecho}", idHecho)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(BodyInserters.fromMultipartData(parts))
                        .retrieve()
                        .bodyToMono(Void.class)
                        .doOnError(err -> System.err.println("Error al actualizar hecho: " + err.getMessage()))
                )
                .then();
    }

}


 */