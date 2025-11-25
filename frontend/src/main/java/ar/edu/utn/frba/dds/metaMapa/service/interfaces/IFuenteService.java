package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionSOLOPARAVIEWDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteOutputAgregador;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IFuenteService {
    Void crearFuente(FuenteDTO fuenteDTO, MultipartFile archivo);
    List<FuenteOutputAgregador> obtenerTodasLasFuentes();
    List<FuenteOutputAgregador> obtenerFuentesSeleccionadas(List<Long> fuentesSeleccionadas);
    List<FuenteOutputAgregador> obtenerFuentesPorColeccion(ColeccionSOLOPARAVIEWDTO Coleccion);
}
