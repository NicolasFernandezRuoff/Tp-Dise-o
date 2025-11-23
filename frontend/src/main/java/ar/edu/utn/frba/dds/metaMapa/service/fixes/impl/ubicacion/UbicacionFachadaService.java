package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.ILocalidadService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IMunicipioService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IProvinciaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UbicacionFachadaService implements IUbicacionService {
    private final IProvinciaService provinciaService;
    private final ILocalidadService localidadService;
    private final IMunicipioService municipioService;
    private final String agregadorUrl;
    private final ObjectMapper mapper;

    public UbicacionFachadaService(IProvinciaService provinciaService,
                                   ILocalidadService localidadService,
                                   IMunicipioService municipioService,
                                   @Value("${agregador.service.url}") String agregadorUrl,
                                   ObjectMapper mapper) {
        this.provinciaService = provinciaService;
        this.localidadService = localidadService;
        this.municipioService = municipioService;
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
    public List<Map<String, Object>> mapearUbicaciones(List<ColeccionDTO> colecciones) {

        return colecciones.stream()
                .filter(c -> c.getHechosPorColeccion() != null)
                .flatMap(c ->
                        c.getHechosPorColeccion().stream()
                                .filter(h -> h.getUbicacion() != null)
                                .map(h -> {
                                    Map<String, Object> mapa = new HashMap<>();
                                    mapa.put("idColeccion", c.getId());
                                    mapa.put("idHecho", h.getId());
                                    mapa.put("latitud", h.getUbicacion().getLatitud());
                                    mapa.put("longitud", h.getUbicacion().getLongitud());
                                    mapa.put("titulo", h.getTitulo());
                                    mapa.put("descripcion", h.getDescripcion());
                                    mapa.put("imagen", (h.getMultimedia() != null && !h.getMultimedia().isEmpty())
                                            ? h.getMultimedia().get(0)
                                            : null);
                                    return mapa;
                                })
                )
                .toList();
    }

    @Override
    public String mapearUbicacionesAJson(List<ColeccionDTO> colecciones) {
        try {
            return mapper.writeValueAsString(mapearUbicaciones(colecciones));
        } catch (Exception e) {
            return "[]";
        }
    }
}

