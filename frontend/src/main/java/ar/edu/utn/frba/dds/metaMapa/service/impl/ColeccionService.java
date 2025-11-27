package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.models.enums.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.service.GraphQlClientService;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAlgoritmoConsensoService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class ColeccionService implements IColeccionService {
    private final IAlgoritmoConsensoService algoritmoDeConsensoService;
    private final WebApiCallerService webApiCallerService;
    private final String agregadorUrl;
    private final String coleccionUrl;
    private final String navegacionUrl;
    private final IHechoService hechoService;
    private final GraphQlClientService graphQlClientService;

    public ColeccionService(IAlgoritmoConsensoService algoritmoDeConsensoService,
                            WebApiCallerService webApiCallerService,
                            IHechoService hechoService,
                            @Value("${agregador.service.url}") String agregadorUrl,
                            @Value("${coleccion.url}") String coleccionUrl,
                            @Value("${navegacion.url}") String navegacionUrl, GraphQlClientService graphQlClientService) {
        this.hechoService = hechoService;
        this.algoritmoDeConsensoService = algoritmoDeConsensoService;
        this.webApiCallerService = webApiCallerService;
        this.agregadorUrl = agregadorUrl;
        this.coleccionUrl = coleccionUrl;
        this.navegacionUrl = navegacionUrl;
        this.graphQlClientService = graphQlClientService;
    }

    @Override
    public List<ColeccionDTO> buscarTodasSoloColecciones() {
        String finalUrl = agregadorUrl + coleccionUrl;
        List<ColeccionDTO> colecciones = this.webApiCallerService.getListPublic(finalUrl, ColeccionDTO.class);
        return this.asignarFotoAColeccion(colecciones);
    }

    public List<ColeccionSOLOPARAVIEWDTO> buscarTodosLosIdsTitulosColecciones() {
        String query = """
        query {
            colecciones {
                id
                titulo
            }
        }
    """;

        // 2. Variables vacías (no hay filtros)
        Map<String, Object> variables = Map.of();

        try {
            // 3. Ejecutamos la llamada PÚBLICA
            List<ColeccionSOLOPARAVIEWDTO> colecciones = graphQlClientService.executePublicQuery(
                    query,
                    variables,
                    "colecciones", // Nombre del campo root en "data"
                    new ParameterizedTypeReference<List<ColeccionSOLOPARAVIEWDTO>>() {}
            );

            return colecciones != null ? colecciones : List.of();

        } catch (Exception e) {
            System.err.println("[ColeccionService] Error obteniendo colecciones para filtros por GraphQL: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    @Override
    public List<ColeccionDTO> buscarColeccionConHechoyCantidaFuentes(){
        String finalUrl = agregadorUrl + coleccionUrl;
        List<ColeccionDTO> colecciones = this.webApiCallerService.getListPublic(finalUrl, ColeccionDTO.class);
        return this.precalcularCampos(colecciones);
    }

    private List<ColeccionDTO> precalcularCampos(List<ColeccionDTO> colecciones) {
        for (ColeccionDTO coleccion : colecciones) {

            Long largoColeccion = this.cantidadDeHechosPorColeccion(
                    coleccion.getId(),
                    new FiltroColeccionDTO()
            );
            coleccion.setCantidadHechos(Math.toIntExact(largoColeccion));

            // Fuentes
            if (coleccion.getFuentes() == null || coleccion.getFuentes().isEmpty()) {
                coleccion.setCantidadFuentes(0);
            } else {
                coleccion.setCantidadFuentes(coleccion.getFuentes().size());
            }

            // Criterios
            if (coleccion.getCriterioDePertenencia() == null || coleccion.getCriterioDePertenencia().isEmpty()) {
                coleccion.setCantidadCriterios(0);
            } else {
                coleccion.setCantidadCriterios(coleccion.getCriterioDePertenencia().size());
            }
        }
        return colecciones;
    }

    private List<ColeccionDTO> asignarFotoAColeccion(List<ColeccionDTO> colecciones) {
        for (ColeccionDTO coleccion : colecciones) {
            String finalUrlFoto = agregadorUrl + coleccionUrl + "/"+ coleccion.getId() + "/foto";
            String foto = this.webApiCallerService.getPublic(finalUrlFoto, String.class);
            coleccion.setImagen(foto);
        }
        return colecciones;
    }

    @Override
    public List<ColeccionSOLOPARAVIEWDTO> buscarTodas(FiltrosAgregadorDTO filtros) {
        String query = """
        query {
            colecciones {
                id
                titulo
                descripcion
                algoritmoConsenso
                # Pedimos fuentes para que calcularCampos().size() funcione
                fuentes {
                    id
                }
                # TRUCO: Usamos un ALIAS (nombreJava: nombreGraphQL)
                # Esto mapea 'criteriosDePertenencia' (Schema) a 'criterioDePertenencia' (Tu DTO Java)
                criterioDePertenencia: criteriosDePertenencia {
                    categoria
                    titulo
                }
            }
        }
    """;

        // 2. Variables vacías (este endpoint no pide filtros por ahora)
        Map<String, Object> variables = Map.of();

        try {
            // 3. Ejecutamos la llamada PÚBLICA
            List<ColeccionSOLOPARAVIEWDTO> colecciones = graphQlClientService.executePublicQuery(
                    query,
                    variables,
                    "colecciones", // Nombre del campo root en "data"
                    new ParameterizedTypeReference<List<ColeccionSOLOPARAVIEWDTO>>() {}
            );

            if (colecciones == null) {
                return List.of();
            }

            // 4. Tu lógica original para contar hechos, fuentes, etc.
            return this.calcularCampos(colecciones);

        } catch (Exception e) {
            System.err.println("[ColeccionService] Error obteniendo colecciones por GraphQL: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }

        /*
        String finalUrl = agregadorUrl + coleccionUrl;
        List<ColeccionDTO> colecciones = this.webApiCallerService.getListPublic(finalUrl, ColeccionDTO.class);
        return this.calcularCampos(colecciones);

         */
    }

    private List<ColeccionSOLOPARAVIEWDTO> calcularCampos(List<ColeccionSOLOPARAVIEWDTO> colecciones) {
        boolean modoPublico = !webApiCallerService.hasAccessToken();
        if (modoPublico) {
            System.out.println("[ColeccionService] Modo público: omitiendo carga de hechos para colecciones");
        }
        for (ColeccionSOLOPARAVIEWDTO c : colecciones) {
            if (!modoPublico) {
                try {
                    c.setHechosPorColeccion(hechoService.solicitarHechosPorIdColeccion(c.getId(), new FiltrosAgregadorDTO()));
                } catch (RuntimeException e) {
                    System.out.println("[ColeccionService] No se pudieron cargar hechos (" + e.getMessage() + ") - degradando a lista vacía");
                    c.setHechosPorColeccion(List.of());
                }
            } else {
                c.setHechosPorColeccion(List.of());
            }
            c.setCantidadHechos(c.getHechosPorColeccion() == null ? 0 : c.getHechosPorColeccion().size());
            c.setCantidadFuentes(c.getFuentes() == null ? 0 : c.getFuentes().size());
            c.setCantidadCriterios(c.getCriterioDePertenencia() == null ? 0 : c.getCriterioDePertenencia().size());

            // Agrego imagen principal solo si hay hechos
            c.setImagen( c.getHechosPorColeccion() != null ?
                    c.getHechosPorColeccion().stream()
                            .filter(h -> h.getMultimedia() != null && !h.getMultimedia().isEmpty())
                            .map(h -> h.getMultimedia().get(0))
                            .findFirst()
                            .orElse(null)
                    : null
            );
        }
        return colecciones;
    }

    @Override
    public List<HechoOutputDTO> buscarTodasFiltrado(FiltrosAgregadorDTO filtros) {
        // Usa el nuevo método unificado
        String queryParams = this.filtrosFactory(filtros);
        String coleccionUrl = "/colecciones/" + filtros.getColeccionId().toString() + "/hechos/irrestrictos" + queryParams;
        String finalUrl = agregadorUrl + navegacionUrl + coleccionUrl;
        System.out.println("La url que getteamos es " + finalUrl);
        return this.webApiCallerService.getListPublic(finalUrl, HechoOutputDTO.class);
    }


    @Override
    public ColeccionDTO crearColeccion(ColeccionDTO nuevaColeccion) {
        String finalUrl = agregadorUrl + coleccionUrl;
        return this.webApiCallerService.post(finalUrl, nuevaColeccion, ColeccionDTO.class);
    }

    @Override
    public ColeccionDTO obtenerColeccionPorId(Long id) {
        ColeccionDTO coleccionDTO = this.webApiCallerService.getPublic(agregadorUrl + coleccionUrl + "/" + id, ColeccionDTO.class);
        return this.precalcularCampos(List.of(coleccionDTO)).get(0); // Siemopre populo el primero
    }

    @Override
    public ColeccionSOLOPARAVIEWDTO obtenerColeccionSOLOPARAVIEWPorId(Long id){
        return this.webApiCallerService.getPublic(agregadorUrl + coleccionUrl + "/" + id, ColeccionSOLOPARAVIEWDTO.class);
    }

    @Override
    public ColeccionSOLOPARAVIEWDTO obtenerColeccionBuenaFuente(Long id) {
        ColeccionSOLOPARAVIEWDTO c = this.obtenerColeccionSOLOPARAVIEWPorId (id);
        return this.precalcularCamposmejor(List.of(c)).get(0);
    }

    private List<ColeccionSOLOPARAVIEWDTO> precalcularCamposmejor(List<ColeccionSOLOPARAVIEWDTO> colecciones) {
        for (ColeccionSOLOPARAVIEWDTO coleccion : colecciones) {

            Long largoColeccion = this.cantidadDeHechosPorColeccion(
                    coleccion.getId(),
                    new FiltroColeccionDTO()
            );
            coleccion.setCantidadHechos(Math.toIntExact(largoColeccion));

            // Fuentes
            if (coleccion.getFuentes() == null || coleccion.getFuentes().isEmpty()) {
                coleccion.setCantidadFuentes(0);
            } else {
                coleccion.setCantidadFuentes(coleccion.getFuentes().size());
            }

            // Criterios
            if (coleccion.getCriterioDePertenencia() == null || coleccion.getCriterioDePertenencia().isEmpty()) {
                coleccion.setCantidadCriterios(0);
            } else {
                coleccion.setCantidadCriterios(coleccion.getCriterioDePertenencia().size());
            }
        }
        return colecciones;
    }

    @Override
    public List<HechoOutputDTO> obtenerHechosDe(Long idColeccion, Boolean modo, FiltroColeccionDTO filtros, int page, int size){
        String queryField = Boolean.TRUE.equals(modo) ? "hechosConsensuados" : "hechosIrrestrictos";

        // construimos la Query Dinámica
        // Usamos %s para insertar 'queryField' y reutilizar la estructura
        String query = String.format("""
            query($idColeccion: ID!, $filtro: FiltrosInput, $page: Int, $size: Int) {
                %s(idColeccion: $idColeccion, filtro: $filtro, page: $page, size: $size) {
                    # Alias para evitar error "Unrecognized field idHecho"
                    idHecho: id 
                    
                    titulo
                    descripcion
                    fechaAcontecimiento
                    fechaAlta
                    categoria 
                    
                    ubicacion {
                        latitud
                        longitud
                        calle 
                        altura
                        localidad {
                            nombre
                        }
                    }
                    
                    multimedia
                    idContribuyente
                    
                    fuenteDTO {
                        id
                    }
                }
            }
        """, queryField);

        Map<String, Object> variables = new HashMap<>();
        variables.put("idColeccion", idColeccion);
        variables.put("filtro", filtros); // Se serializa a FiltrosInput automáticamente
        variables.put("page", page);
        variables.put("size", size);

        try {
            List<HechoOutputDTO> hechos = graphQlClientService.executePublicQuery(
                    query,
                    variables,
                    queryField, // Le decimos qué campo buscar en la respuesta "data"
                    new ParameterizedTypeReference<List<HechoOutputDTO>>() {}
            );

            if (hechos == null) {
                return List.of();
            }

            // 5. Lógica de filtrado local (Original tuya)
            // Filtramos por fuente si el filtro lo requiere
            if (filtros != null && filtros.getIdFuentes() != null && !filtros.getIdFuentes().isEmpty()) {
                return hechos.stream()
                        .filter(h -> h.getFuenteDTO() != null && filtros.getIdFuentes().contains(h.getFuenteDTO().getId()))
                        .toList();
            }

            return hechos;

        } catch (Exception e) {
            System.err.println("[HechoService] Error GraphQL en " + queryField + ": " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }

        /*
        String modoUrl;
        if (modo) {
            modoUrl = "consensuados";
        } else {
            modoUrl = "irrestrictos";
        }
        // Usa la sobrecarga de filtrosFactory
        String queryParams = this.filtrosFactory(filtros);
        String pagination = (queryParams.isBlank() ? "?" : "&") + "page=" + page + "&size=" + size;

        String finalUrl = agregadorUrl + navegacionUrl + coleccionUrl + "/" + idColeccion + "/hechos/" + modoUrl + queryParams + pagination;

        List<HechoOutputDTO> hechos = this.webApiCallerService.getListPublic(finalUrl, HechoOutputDTO.class);
        return (filtros.getIdFuentes() != null)? hechos.stream().filter(h -> filtros.getIdFuentes().contains(h.getFuenteDTO().getId())).toList() : hechos;
    */
    }


    @Override
    public List<AlgoritmoConsensoDTO> obtenerAlgoritmosConsenso() {
        return algoritmoDeConsensoService.getAlgoritmosConsenso();
    }

    // El método ahora acepta FiltrosAgregadorDTO
    public String filtrosFactory(FiltrosAgregadorDTO filtros) {
        // Se llama al método base con la información de FiltrosAgregadorDTO
        return this.filtrosFactoryBase(
                filtros.getCategorias(),
                filtros.getTitulos(),
                filtros.getProvincias(),
                filtros.getMunicipios(),
                filtros.getLocalidades(),
                filtros.getFechaInicio(),
                filtros.getFechaFin(),
                filtros.getFuentes()
        );
    }

    // Nueva sobrecarga para FiltroColeccionDTO
    public String filtrosFactory(FiltroColeccionDTO filtros) {
        // Se llama al método base con la información de FiltroColeccionDTO
        return this.filtrosFactoryBase(
                filtros.getCategorias(),
                filtros.getTitulos(),
                filtros.getProvincias(),
                filtros.getMunicipios(),
                filtros.getLocalidades(),
                Optional.ofNullable(filtros.getFechaInicio()), // Convierte String a Optional<String>
                Optional.ofNullable(filtros.getFechaFin()),     // Convierte String a Optional<String>
                List.of() // FiltroColeccionDTO no tiene fuentes, se envía lista vacía
        );
        // Nota: El ModoNavegacion se maneja en el path de la URL en obtenerHechosDe, no es necesario aquí.
    }


    /**
     * Función unificada para la construcción de parámetros de consulta.
     * @param categorias Lista de categorías.
     * @param titulos Lista de títulos.
     * @param provincias Lista de provincias.
     * @param municipios Lista de municipios.
     * @param localidades Lista de localidades.
     * @param fechaInicio Fecha de inicio opcional.
     * @param fechaFin Fecha de fin opcional.
     * @param fuentes Lista de IDs de fuentes.
     * @return String con los parámetros de consulta URL, comenzando con '?' si hay filtros.
     */
    private String filtrosFactoryBase(
            List<String> categorias,
            List<String> titulos,
            List<String> provincias,
            List<String> municipios,
            List<String> localidades,
            Optional<String> fechaInicio,
            Optional<String> fechaFin,
            List<Long> fuentes
    ) {
        StringBuilder queryBuilder = new StringBuilder();
        String prefix = "?";

        // 1. Categorías
        if (categorias != null && !categorias.isEmpty()) {
            String encodedValue = categorias.stream()
                    .map(this::encodeValue)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("categorias=").append(encodedValue);
            prefix = "&";
        }

        // 2. Títulos
        if (titulos != null && !titulos.isEmpty()) {
            String encodedValue = titulos.stream()
                    .map(this::encodeValue)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("titulos=").append(encodedValue);
            prefix = "&";
        }

        // 3. Provincias
        if (provincias != null && !provincias.isEmpty()) {
            String encodedValue = provincias.stream()
                    .map(this::encodeValue)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("provincias=").append(encodedValue);
            prefix = "&";
        }

        // 4. Municipios
        if (municipios != null && !municipios.isEmpty()) {
            String encodedValue = municipios.stream()
                    .map(this::encodeValue)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("municipios=").append(encodedValue);
            prefix = "&";
        }

        // 5. Localidades
        if (localidades != null && !localidades.isEmpty()) {
            String encodedValue = localidades.stream()
                    .map(this::encodeValue)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("localidades=").append(encodedValue);
            prefix = "&";
        }

        // 6. Fuentes (Sólo disponible en FiltrosAgregadorDTO, pero el método base lo soporta)
        if (fuentes != null && !fuentes.isEmpty()) {
            String value = fuentes.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("fuentes=").append(value);
            prefix = "&";
        }

        // 7. Fecha de Inicio
        if (fechaInicio != null && fechaInicio.isPresent()) {
            queryBuilder.append(prefix).append("fechaInicio=").append(encodeValue(fechaInicio.get()));
            prefix = "&";
        }

        // 8. Fecha Fin
        if (fechaFin != null && fechaFin.isPresent()) {
            queryBuilder.append(prefix).append("fechaFin=").append(encodeValue(fechaFin.get()));
            prefix = "&";
        }

        return queryBuilder.toString();
    }


    /**
     * Función auxiliar para codificar un valor de parámetro URL.
     */
    private String encodeValue(String value) {
        try {
            // Aseguramos que solo se codifique si el valor no es nulo.
            return value != null ? URLEncoder.encode(value, StandardCharsets.UTF_8) : "";
        } catch (Exception e) {
            // Manejo de excepción básico, en producción podría requerir un logging más robusto.
            return value;
        }
    }
    @Override
    public Void eliminarColeccion(Long idColeccion){
        return this.webApiCallerService.delete(agregadorUrl + coleccionUrl + "/" + idColeccion);
    }

    @Override
    public ColeccionSOLOPARAVIEWDTO modificarColeccion(ColeccionDTO updated, ColeccionSOLOPARAVIEWDTO base) {
        ColeccionSOLOPARAVIEWDTO coleccionNormalizada = this.normalizarColeccion(updated, base);
        return this.webApiCallerService.patch(agregadorUrl + coleccionUrl, coleccionNormalizada, ColeccionSOLOPARAVIEWDTO.class);
    }

    private ColeccionSOLOPARAVIEWDTO normalizarColeccion(ColeccionDTO updated, ColeccionSOLOPARAVIEWDTO base) {

        if (updated == null) return base;

        ColeccionSOLOPARAVIEWDTO res = new ColeccionSOLOPARAVIEWDTO();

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
                        ? null
                        : updated.getCriterioDePertenencia().stream().filter(c -> !c.getEliminado()).toList()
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

    private List<FuenteDTO> mergeFuentes(List<FuenteOutputAgregador> updated, List<FuenteDTO> base) {
        System.out.println("mergeFuentes" + base);
        if (base != null && !base.isEmpty()) {
            base.forEach(f -> {
                f.setIdFuente(f.getIdExterno());
                f.setOrigen(f.getTipoFuente());
            });
        }

        System.out.println("Despues del forecha" + base);



        if (updated == null && base == null) return null;
        if (updated == null) {
            return base;
        }
        if (base == null) return mapToFuenteDTOList(updated);

        System.out.println("antes del result" + base);

        List<FuenteDTO> result = new ArrayList<>();
        result.addAll(base);
        result.addAll(mapToFuenteDTOList(updated));

        System.out.println("antes del result" + result);

        return result;
    }

    // Misma función auxiliar que ya usás:
    private boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private List<FuenteDTO> mapToFuenteDTOList(List<FuenteOutputAgregador> fuentes) {
        if (fuentes == null) return null;

        return fuentes.stream()
                .map(this::mapToFuenteDTO)
                .collect(Collectors.toList());
    }

    private FuenteDTO mapToFuenteDTO(FuenteOutputAgregador fuente) {
        if (fuente == null) return null;

         FuenteDTO fuentenueva = FuenteDTO.builder()
                            .id(fuente.getId())
                            .idExterno(fuente.getIdExterno())
                            .tipoFuente(fuente.getTipoFuente())
                            .path(fuente.getPath())
                            .apiKey(null)   // si después querés cargarla, lo agregamos
                            .build();

         System.out.println("FunteNueva" + fuentenueva);
        System.out.println("FunteAnterior" + fuente);

        fuentenueva.setIdFuente(fuentenueva.getId());
        fuentenueva.setOrigen(fuentenueva.getTipoFuente());

        return fuentenueva;
    }


    @Override
    public Long cantidadDeHechosPorColeccion(Long idColeccion, FiltroColeccionDTO filtros){
        String queryParams = this.filtrosFactory(filtros);
        System.out.println(queryParams);
        return this.webApiCallerService.getPublic(agregadorUrl  + coleccionUrl + "/" + idColeccion + "/" + "cantidad-hechos" + queryParams, Long.class);
    }
}