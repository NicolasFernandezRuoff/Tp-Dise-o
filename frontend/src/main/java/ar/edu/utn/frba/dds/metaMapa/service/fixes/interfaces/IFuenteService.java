package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FuenteDTO;
import org.springframework.web.multipart.MultipartFile;

public interface IFuenteService {
    void crearFuente(FuenteDTO fuenteDTO, MultipartFile archivo);
}

