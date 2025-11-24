package ar.edu.utn.frba.dds.metaMapa.service.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ubicacion.IUbicacionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ubicacion.ILocalidadService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ubicacion.IMunicipioService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ubicacion.IProvinciaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UbicacionFachadaService implements IUbicacionService {
    private final IProvinciaService provinciaService;
    private final ILocalidadService localidadService;
    private final IMunicipioService municipioService;
    private final IHechoService hechoService;
    private final String agregadorUrl;
    private final ObjectMapper mapper;

    public UbicacionFachadaService(IProvinciaService provinciaService,
                                   ILocalidadService localidadService,
                                   IMunicipioService municipioService,
                                   IHechoService hechoService,
                                   @Value("${agregador.service.url}") String agregadorUrl,
                                   ObjectMapper mapper) {
        this.provinciaService = provinciaService;
        this.localidadService = localidadService;
        this.municipioService = municipioService;
        this.hechoService = hechoService;
        this.agregadorUrl = agregadorUrl;
        this.mapper = mapper;
    }

    public List<ProvinciaDTO> getProvincias() {
        return this.provinciaService.getProvincias(agregadorUrl);
    }

    public List<MunicipioDTO> getMunicipios(String provincia) {
        return this.municipioService.getMunicipios(agregadorUrl, provincia);
    }


    public List<LocalidadDTO> getLocalidades(String municipio) {
        return this.localidadService.getLocalidades(agregadorUrl, municipio);
    }


    // Para no repetir y no ensuciar tanto el controlelr
    @Override
    public List<Map<String, Object>> mapearUbicaciones(List<ColeccionDTO> colecciones, FiltrosAgregadorDTO filtros) {

        System.out.println("mapearUbicaciones");
        colecciones.forEach(c -> System.out.println("Colección: " + c));
        System.out.println("Cantidad de Colecciones: " + colecciones.size());

        // FIX: evitar NPE con hechosPorColeccion
        System.out.println("Cantidad de hechos (pre-cargados): " +
                colecciones.stream()
                        .mapToLong(c -> c.getHechosPorColeccion() == null ? 0 : c.getHechosPorColeccion().size())
                        .sum()
        );

        System.out.println("ANTES DEL FLATMAP");

        return colecciones.stream()
                .flatMap(c -> {
                    System.out.println("Iterando coleccion id: " + c.getId());

                    // Si la colección ya trae hechos precargados (modo público no trae, autenticado sí tras calcularCampos)
                    List<?> hechos = c.getHechosPorColeccion();
                    if (hechos == null || hechos.isEmpty()) {
                        try {
                            // Intentar cargar hechos si no estaban disponibles (solo funcionará si hay token)
                            hechos = this.hechoService.solicitarHechosPorIdColeccion(c.getId(), filtros);
                        } catch (RuntimeException e) {
                            System.out.println("[UbicacionFachadaService] No se pudieron cargar hechos para coleccion " + c.getId() + ": " + e.getMessage());
                            hechos = List.of();
                        }
                    }

                    return hechos.stream().map(hObj -> {
                        var h = (ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO) hObj; // casteo seguro por diseño
                        System.out.println("Hechos: " + h);

                        Map<String, Object> mapa = new HashMap<>();
                        mapa.put("idColeccion", c.getId());
                        mapa.put("idHecho", h.getId());
                        mapa.put("latitud", h.getUbicacion() != null ? h.getUbicacion().getLatitud() : null);
                        mapa.put("longitud", h.getUbicacion() != null ? h.getUbicacion().getLongitud() : null);
                        mapa.put("titulo", h.getTitulo());
                        mapa.put("descripcion", h.getDescripcion());
                        mapa.put("imagen", (h.getMultimedia() != null && !h.getMultimedia().isEmpty())
                                ? h.getMultimedia().get(0)
                                : null);
                        return mapa;
                    });
                })
                .toList();
    }

    @Override
    public List<Map<String, Object>> mapearUbicacionesdeHecho(List<HechoOutputDTO> hechos) {


        System.out.println("mapearUbicacionesdeHecho");
        System.out.println("Cantidad de hechos a mapear: " + hechos.size());

        return hechos.stream()
                .map(h -> {
                    Map<String, Object> mapa = new HashMap<>();

                    mapa.put("idHecho", h.getId());

                    if (h.getUbicacion() != null) {
                        mapa.put("latitud", h.getUbicacion().getLatitud());
                        mapa.put("longitud", h.getUbicacion().getLongitud());
                    } else {
                        mapa.put("latitud", null);
                        mapa.put("longitud", null);
                    }

                    mapa.put("titulo", h.getTitulo());
                    mapa.put("descripcion", h.getDescripcion());
                    mapa.put("imagen", (h.getMultimedia() != null && !h.getMultimedia().isEmpty())
                            ? h.getMultimedia().get(0)
                            : null);
                    return mapa;
                })
                .toList();
    }

    @Override
    public String mapearUbicacionesAJson(List<ColeccionDTO> colecciones, FiltrosAgregadorDTO filtros) {
        try {
            return mapper.writeValueAsString(mapearUbicaciones(colecciones, filtros));
        } catch (Exception e) {
            return "[]";
        }
    }

    @Override
    public String mapearUbicacionesDeHechosAJson(List<HechoOutputDTO> hechos) {
        try {
            return mapper.writeValueAsString(mapearUbicacionesdeHecho(hechos));
        } catch (Exception e){
            return "[]";
        }
    }
}
