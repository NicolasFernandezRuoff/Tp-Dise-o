package ar.edu.utn.frba.dds.metaMapa.services;


import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.TipoLector;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArchivoInvalidoException;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface IEstaticaService {
    List<HechoDTO> obtenerHechosPorFuente(Long id, LocalDateTime updateAt);
    List<HechoDTO> obternerTodosLosHechosDeEstatica(LocalDateTime updateAt);
    Mono<String> agregarPath(FilePart file, TipoLector tipoLector);
}
