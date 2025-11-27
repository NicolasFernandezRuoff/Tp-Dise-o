package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.PageDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import org.hibernate.query.Page;
import org.springframework.web.multipart.MultipartFile;

import java.awt.print.Pageable;
import java.util.List;

public interface IHechoService {
    void guardarHecho(HechoInputDTO hecho, List<MultipartFile> fotos, Long idUsuario);
    List<HechoInputDTO> solicitarHechosPorIdColeccion(Long idColeccion, FiltrosAgregadorDTO filtrosDTO);
    HechoOutputDTO conseguirHechoPorColeccion(Long idHcho);
    PageDTO<HechoOutputDTO> obtenerHechosPorContribuyente(Long idContribuyente, int page, int size);
    HechoOutputDTO obtenerHechoPorId(Long idHecho);
    void actualizarHecho(Long idHecho, HechoInputDTO hechoActualizado, List<MultipartFile> fotos);
    HechoInputDTO actualizarHechosConCamposNuevos(HechoInputDTO hechoActualizado, HechoOutputDTO hechoBase);
}

