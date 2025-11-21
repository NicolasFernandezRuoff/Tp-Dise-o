package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IHechoService {
    void guardarHecho(HechoInputDTO hecho, List<MultipartFile> fotos, Long idUsuario);
    List<HechoOutputDTO> solicitarHechosPorIdColeccion(Long idColeccion, FiltrosAgregadorDTO filtrosDTO);
    HechoOutputDTO conseguirHechoPorColeccion(Long idHcho);
    List<HechoOutputDTO> obtenerHechosPorContribuyente(Long idContribuyente);
    HechoOutputDTO obtenerHechoPorId(Long idHecho);
    void actualizarHecho(Long idHecho, HechoInputDTO hechoActualizado, List<MultipartFile> fotos);
}

