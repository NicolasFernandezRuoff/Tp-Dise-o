package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.PageDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.*;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.GraphQlClientService;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;


@Service
public class HechoService implements IHechoService {
    private final WebApiCallerService webApiCallerService;
    private final String baseUrlHecho;
    private final String dinamicaBaseUrl;
    private final String navegacionUrl;
    private final String usuario;
    private final String agregacionBaseUrl;
    private final String hechoBaseUrl;
    private final String colocacionBaseUrl;
    private final GraphQlClientService graphQlClientService;

    public HechoService(
            @Value("${agregador.service.url}") String agregacionBaseUrl,
            @Value("${navegacion.url}") String navegacionUrl,
            @Value("${coleccion.url}") String coleccionesUrl,
            @Value("${APIDinamica.id-fuente}") Long idFuenteDinamica,
            @Value("${hechos.usuario.url}") String usuario, // /usuarios Despues vuene un {id}
            @Value("${hechos.url}") String hecosUrl,
            WebApiCallerService webApiCallerService,
            GraphQlClientService graphQlClientService) {
        this.colocacionBaseUrl = coleccionesUrl;
        this.agregacionBaseUrl = agregacionBaseUrl;
        this.webApiCallerService = webApiCallerService;
        this.baseUrlHecho = "/hechos";
        this.dinamicaBaseUrl = "/api/dinamicas/fuentes/" + idFuenteDinamica;
        this.navegacionUrl = navegacionUrl;
        this.usuario = usuario;
        this.hechoBaseUrl = hecosUrl;
        this.graphQlClientService = graphQlClientService;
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

    @Override
    public List<HechoInputDTO> solicitarHechosPorIdColeccion(Long idColeccion, FiltrosAgregadorDTO filtrosDTO) {
        System.out.println("Id de coleccione" + idColeccion);

        String modoPath = filtrosDTO.getModoCurado() ? "curados" : "irrestrictos";
        StringBuilder urlBuilder = new StringBuilder()
                .append(agregacionBaseUrl)
                .append(navegacionUrl)
                .append(colocacionBaseUrl)
                .append("/")
                .append(idColeccion)
                .append(hechoBaseUrl)
                .append("/")
                .append(modoPath);


        boolean firstParam = true;
        if (filtrosDTO.getCategorias() != null && !filtrosDTO.getCategorias().isEmpty()) {
            for (String categoria : filtrosDTO.getCategorias()) {
                urlBuilder.append(firstParam ? "?" : "&").append("categorias=").append(categoria);
                firstParam = false;
            }
        }
        if (filtrosDTO.getTitulos() != null && !filtrosDTO.getTitulos().isEmpty()) {
            for (String titulo : filtrosDTO.getTitulos()) {
                urlBuilder.append(firstParam ? "?" : "&").append("titulos=").append(titulo);
                firstParam = false;
            }
        }
        if (filtrosDTO.getProvincias() != null && !filtrosDTO.getProvincias().isEmpty()) {
            for (String provincia : filtrosDTO.getProvincias()) {
                urlBuilder.append(firstParam ? "?" : "&").append("provincias=").append(provincia);
                firstParam = false;
            }
        }
        if (filtrosDTO.getMunicipios() != null && !filtrosDTO.getMunicipios().isEmpty()) {
            for (String municipio : filtrosDTO.getMunicipios()) {
                urlBuilder.append(firstParam ? "?" : "&").append("municipios=").append(municipio);
                firstParam = false;
            }
        }
        if (filtrosDTO.getLocalidades() != null && !filtrosDTO.getLocalidades().isEmpty()) {
            for (String localidad : filtrosDTO.getLocalidades()) {
                urlBuilder.append(firstParam ? "?" : "&").append("localidades=").append(localidad);
                firstParam = false;
            }
        }
        if (filtrosDTO.getFuentes() != null && !filtrosDTO.getFuentes().isEmpty()) {
            for (Long fuente : filtrosDTO.getFuentes()) {
                urlBuilder.append(firstParam ? "?" : "&").append("fuentes=").append(fuente);
                firstParam = false;
            }
        }
        if (filtrosDTO.getFechaInicio().isPresent() && !filtrosDTO.getFechaInicio().get().isBlank()) {
            urlBuilder.append(firstParam ? "?" : "&").append("fechaInicio=").append(filtrosDTO.getFechaInicio().get());
            firstParam = false;
        }
        if (filtrosDTO.getFechaFin().isPresent() && !filtrosDTO.getFechaFin().get().isBlank()) {
            urlBuilder.append(firstParam ? "?" : "&").append("fechaFin=").append(filtrosDTO.getFechaFin().get());
        }

        String urlFinal = urlBuilder.toString();

        // Fallback: si no hay token usamos endpoint público (suponiendo que irrestrictos es público)
        try {
            if (webApiCallerService.hasAccessToken()) {
                return webApiCallerService.getList(urlFinal, HechoInputDTO.class);
            } else {
                System.out.println("[HechoService] Modo público: usando getListPublic para URL " + urlFinal);
                return webApiCallerService.getListPublic(urlFinal, HechoInputDTO.class);
            }
        } catch (RuntimeException e) {
            System.out.println("[HechoService] Error recuperando hechos (" + e.getMessage() + ") -> devolviendo lista vacía");
            return List.of();
        }
    }

    @Override
    public HechoOutputDTO conseguirHechoPorColeccion(Long idHecho) {
        String url = navegacionUrl + "/hechos/" + idHecho;
        return webApiCallerService.get(url, HechoOutputDTO.class);
    }

    @Override
    public PageDTO<HechoOutputDTO> obtenerHechosPorContribuyente(Long idContribuyente, int page, int size) {

        String query = """
            query($idUsuario: ID!, $page: Int, $size: Int) {
                hechosDe(idUsuario: $idUsuario, page: $page, size: $size) {
                    content {
                        idHecho: id
                        titulo
                        descripcion
                        fechaAcontecimiento
                        categoria
                        fechaAlta
                        ubicacion {
                            latitud
                            longitud
                            calle
                            altura
                        }
                        multimedia
                    }
                    totalPages
                    totalElements
                }
            }
        """;

        // 2. Preparamos las variables
        Map<String, Object> variables = Map.of(
                "idUsuario", idContribuyente,
                "page", page,
                "size", size
        );

        try {
            // 3. Ejecutamos
            return graphQlClientService.executeQuery(
                    query,
                    variables,
                    "hechosDe", // El nombre de la query en el 'data'
                    new ParameterizedTypeReference<PageDTO<HechoOutputDTO>>() {}
            );
        } catch (Exception e) {
            e.printStackTrace();
            return new PageDTO<>();
        }

         /*

        String url = agregacionBaseUrl + usuario + "/" + idContribuyente + hechoBaseUrl + "?page=" + page +"&size=" + size;

        try {
            PageDTO<HechoOutputDTO> pagina = webApiCallerService.get(
                    url,
                    new ParameterizedTypeReference<PageDTO<HechoOutputDTO>>() {}
            );
            System.out.println("  - Hechos obtenidos: " + pagina.getContent().size());
            return pagina;
        } catch (Exception e) {
            System.err.println("  - ERROR al obtener hechos: " + e.getMessage());
            System.err.println("  - Tipo de error: " + e.getClass().getName());
            e.printStackTrace();
            return new PageDTO<>();
        }

          */
    }

    @Override
    public HechoOutputDTO obtenerHechoPorId(Long idHecho) {
        String url = agregacionBaseUrl + navegacionUrl + baseUrlHecho + "/" + idHecho;
        return webApiCallerService.getPublic(url, HechoOutputDTO.class);
    }


    @Override
    public void actualizarHecho(Long idHecho, HechoInputDTO hechoActualizado, List<MultipartFile> fotos) {
        ObjectMapper mapper = new ObjectMapper();

        try {
            String hechoJson = mapper.writeValueAsString(hechoActualizado);

            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("hecho", hechoJson).contentType(MediaType.APPLICATION_JSON);

            if (fotos != null && !fotos.isEmpty()) {
                for (MultipartFile file : fotos) {
                    Path tempFile = Files.createTempFile("upload-", file.getOriginalFilename());
                    Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

                    builder.part("file", new FileSystemResource(tempFile.toFile()))
                            .filename(file.getOriginalFilename())
                            .contentType(MediaType.parseMediaType(file.getContentType()));
                }
            }

            MultiValueMap<String, Object> parts = (MultiValueMap<String, Object>)(Object) builder.build();
            String finalUrl = dinamicaBaseUrl + baseUrlHecho + "/" + idHecho;

            webApiCallerService.putMultiPart(finalUrl, parts, Void.class);

        } catch (IOException e) {
            throw new RuntimeException("Error al procesar el hecho o archivos: " + e.getMessage(), e);
        }
    }

    public HechoInputDTO actualizarHechosConCamposNuevos(HechoInputDTO hechoActualizado, HechoOutputDTO hechoBase) {

        return HechoInputDTO.builder()
                .id(hechoBase.getId())
                .titulo( isNullOrEmpty(hechoActualizado.getTitulo())
                        ? hechoBase.getTitulo()
                        : hechoActualizado.getTitulo() )
                .descripcion( isNullOrEmpty(hechoActualizado.getDescripcion())
                        ? hechoBase.getDescripcion()
                        : hechoActualizado.getDescripcion() )
                .categoria( isNullOrEmpty(hechoActualizado.getCategoria())
                        ? hechoBase.getCategoria()
                        : hechoActualizado.getCategoria() )
                .fechaAcontecimiento( isNullOrEmpty(hechoActualizado.getFechaAcontecimiento())
                        ? hechoBase.getFechaAcontecimiento()
                        : hechoActualizado.getFechaAcontecimiento() )
                .idContribuyente( hechoActualizado.getIdContribuyente() == null
                        ? hechoBase.getIdContribuyente()
                        : hechoActualizado.getIdContribuyente() )
                .multimedia( hechoActualizado.getMultimedia() == null
                        ? hechoBase.getMultimedia()
                        : hechoActualizado.getMultimedia() )
                .ubicacion(mergeUbicacion(hechoActualizado.getUbicacion(), hechoBase.getUbicacion()
                ))
                .build();
    }

    private boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private UbicacionDTO mergeUbicacion(UbicacionDTO updated, UbicacionDTO base) {
        if (base == null) return updated;
        if (updated == null) return base;

        UbicacionDTO res = new UbicacionDTO();
        res.setCalle( isNullOrEmpty(updated.getCalle()) ? base.getCalle() : updated.getCalle() );
        res.setAltura( updated.getAltura() == null ? base.getAltura() : updated.getAltura() );
        res.setLatitud( isNullOrEmpty(updated.getLatitud()) ? base.getLatitud() : updated.getLatitud() );
        res.setLongitud( isNullOrEmpty(updated.getLongitud()) ? base.getLongitud() : updated.getLongitud() );
        res.setLocalidad( mergeLocalidad(updated.getLocalidad(), base.getLocalidad()) );
        return res;
    }

    private LocalidadDTO mergeLocalidad(LocalidadDTO updated, LocalidadDTO base) {
        if (base == null) return updated;
        if (updated == null) return base;

        LocalidadDTO res = new LocalidadDTO();
        res.setNombre( isNullOrEmpty(updated.getNombre()) ? base.getNombre() : updated.getNombre() );
        res.setMunicipio( mergeMunicipio(updated.getMunicipio(), base.getMunicipio()) );
        return res;
    }

    private MunicipioDTO mergeMunicipio(MunicipioDTO updated, MunicipioDTO base) {
        if (base == null) return updated;
        if (updated == null) return base;

        MunicipioDTO res = new MunicipioDTO();
        res.setNombre( isNullOrEmpty(updated.getNombre()) ? base.getNombre() : updated.getNombre() );
        res.setProvincia( mergeProvincia(updated.getProvincia(), base.getProvincia()) );
        return res;
    }

    private ProvinciaDTO mergeProvincia(ProvinciaDTO updated, ProvinciaDTO base) {
        if (base == null) return updated;
        if (updated == null) return base;

        ProvinciaDTO res = new ProvinciaDTO();
        res.setNombre( isNullOrEmpty(updated.getNombre()) ? base.getNombre() : updated.getNombre() );
        res.setPais( mergePais(updated.getPais(), base.getPais()) );
        return res;
    }

    private PaisDTO mergePais(PaisDTO updated, PaisDTO base) {
        if (base == null) return updated;
        if (updated == null) return base;

        PaisDTO res = new PaisDTO();
        res.setNombre( isNullOrEmpty(updated.getNombre()) ? base.getNombre() : updated.getNombre() );
        return res;
    }


}