package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoService {
    void guardarHecho(HechoInputDTO hecho, List<MultipartFile> imagenes, Long idUsuario);
}
