package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAlgoritmoConsensoService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ColeccionService implements IColeccionService {
    private final IAlgoritmoConsensoService algoritmoDeConsensoService;
    private final WebApiCallerService webApiCallerService;
    private final String agregadorUrl;
    private final String coleccionUrl;
    private final String navegacionUrl;
    private final IHechoService hechoService;

    public ColeccionService(IAlgoritmoConsensoService algoritmoDeConsensoService,
                            WebApiCallerService webApiCallerService,
                            IHechoService hechoService,
                            @Value("${agregador.service.url}") String agregadorUrl,
                            @Value("${coleccion.url}") String coleccionUrl,
                            @Value("${navegacion.url}") String navegacionUrl) {
        this.hechoService = hechoService;
        this.algoritmoDeConsensoService = algoritmoDeConsensoService;
        this.webApiCallerService = webApiCallerService;
        this.agregadorUrl = agregadorUrl;
        this.coleccionUrl = coleccionUrl;
        this.navegacionUrl = navegacionUrl;
    }

    @Override
    public List<ColeccionDTO> buscarTodas(FiltrosAgregadorDTO filtros) {
        String finalUrl = agregadorUrl + coleccionUrl;
        List<ColeccionDTO> colecciones = this.webApiCallerService.getListPublic(finalUrl, ColeccionDTO.class);
        return this.calcularCampos(colecciones);
    }

    private List<ColeccionDTO> calcularCampos(List<ColeccionDTO> colecciones) {
        boolean modoPublico = !webApiCallerService.hasAccessToken();
        if (modoPublico) {
            System.out.println("[ColeccionService] Modo público: omitiendo carga de hechos para colecciones");
        }
        for (ColeccionDTO c : colecciones) {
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
        String queryParams = this.filtrosFactory(filtros);
        String coleccionUrl = "/colecciones/" + filtros.getColeccionId().toString() + "/hechos/irrestrictos" + queryParams;
        String finalUrl = agregadorUrl + navegacionUrl + coleccionUrl;
        System.out.println("La url que getteamos es " + finalUrl);
        return this.webApiCallerService.getListPublic(finalUrl, HechoOutputDTO.class);
    }

    private String filtrosFactory(FiltrosAgregadorDTO filtros) {
        // Usamos UriComponentsBuilder de Spring para facilitar la construcción de la URL
        // y la codificación de los parámetros, aunque también podría usarse un StringBuilder
        // y codificación manual si Spring no estuviera disponible.
        // Optamos por la construcción manual simple para un entorno más genérico.

        // Si necesitas usar una librería que maneje mejor la URL, como UriComponentsBuilder
        // de Spring, el código sería más limpio, pero aquí va una solución con Java estándar
        // y StringBuilder para mayor portabilidad.

        StringBuilder queryBuilder = new StringBuilder();
        String prefix = "?"; // El primer parámetro usa '?'

        // --- Parámetros de Lista de Strings ---

        // 1. Categorías
        if (!filtros.getCategorias().isEmpty()) {
            String encodedValue = filtros.getCategorias().stream()
                    .map(this::encodeValue)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("categorias=").append(encodedValue);
            prefix = "&"; // Los siguientes usan '&'
        }

        // 2. Títulos
        if (!filtros.getTitulos().isEmpty()) {
            String encodedValue = filtros.getTitulos().stream()
                    .map(this::encodeValue)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("titulos=").append(encodedValue);
            prefix = "&";
        }

        // 3. Provincias
        if (!filtros.getProvincias().isEmpty()) {
            String encodedValue = filtros.getProvincias().stream()
                    .map(this::encodeValue)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("provincias=").append(encodedValue);
            prefix = "&";
        }

        // 4. Municipios
        if (!filtros.getMunicipios().isEmpty()) {
            String encodedValue = filtros.getMunicipios().stream()
                    .map(this::encodeValue)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("municipios=").append(encodedValue);
            prefix = "&";
        }

        // 5. Localidades
        if (!filtros.getLocalidades().isEmpty()) {
            String encodedValue = filtros.getLocalidades().stream()
                    .map(this::encodeValue)
                    .collect(Collectors.joining(","));
            queryBuilder.append(prefix).append("localidades=").append(encodedValue);
            prefix = "&";
        }

        // --- Parámetro de Lista de Longs (Fuentes) ---

        // 6. Fuentes (se asume que se envían como una lista separada por comas)
        if (!filtros.getFuentes().isEmpty()) {
            String value = filtros.getFuentes().stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            // Los Longs no necesitan codificación URL, pero el stream es útil para unirlos
            queryBuilder.append(prefix).append("fuentes=").append(value);
            prefix = "&";
        }

        // --- Parámetros Opcionales de Fechas (String) ---

        // 7. Fecha de Inicio
        if (filtros.getFechaInicio().isPresent()) {
            queryBuilder.append(prefix).append("fechaInicio=").append(encodeValue(filtros.getFechaInicio().get()));
            prefix = "&";
        }

        // 8. Fecha Fin
        if (filtros.getFechaFin().isPresent()) {
            queryBuilder.append(prefix).append("fechaFin=").append(encodeValue(filtros.getFechaFin().get()));
            prefix = "&";
        }

        // --- Parámetro Booleano (Modo Curado) ---
        // El modo Curado ya se maneja en la URL base con el path /irrestrictos
        // Pero si se quisiera incluir como parámetro, aquí estaría:
    /*
    if (filtros.getModoCurado() != null) {
        // Asumiendo que el valor por defecto es false y el API necesita true o false explícito
        queryBuilder.append(prefix).append("modoCurado=").append(filtros.getModoCurado().toString());
        prefix = "&";
    }
    */

        return queryBuilder.toString();
    }

    /**
     * Función auxiliar para codificar un valor de parámetro URL.
     */
    private String encodeValue(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8);
        } catch (Exception e) {
            // Manejo de excepción básico, en producción podría requerir un logging más robusto.
            // Como UTF-8 siempre debería estar soportado, es poco probable que falle.
            return value;
        }
    }

    @Override
    public ColeccionDTO crearColeccion(ColeccionDTO nuevaColeccion) {
        String finalUrl = agregadorUrl + coleccionUrl;
        return this.webApiCallerService.post(finalUrl, nuevaColeccion, ColeccionDTO.class);
    }

    @Override
    public ColeccionDTO obtenerColeccionPorId(Long id) {
        return this.webApiCallerService.get(agregadorUrl + coleccionUrl + "/" + id, ColeccionDTO.class);
    }

    @Override
    public List<HechoOutputDTO> obtenerHechosDe(Long idColeccion, ModoNavegacion modo) {
        String finalUrl = agregadorUrl + navegacionUrl + coleccionUrl + "/" + idColeccion + "/hechos/";
        String modoUrl = switch (modo) {
            case CONSENSUADOS -> "consensuados";
            default -> "irrestrictos";
        };

        return this.webApiCallerService.getListPublic(finalUrl + modoUrl, HechoOutputDTO.class);
    }

    @Override
    public List<AlgoritmoConsensoDTO> obtenerAlgoritmosConsenso() {
        return algoritmoDeConsensoService.getAlgoritmosConsenso();
    }
}
