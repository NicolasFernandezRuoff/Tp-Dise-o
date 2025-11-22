package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.IEstaticaController;
import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.TipoLector;
import ar.edu.utn.frba.dds.metaMapa.services.impl.EstaticaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import org.springframework.http.codec.multipart.FilePart;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;


@RestController
@RequestMapping("/api/estaticas")
public class EstaticaController implements IEstaticaController {
    private final static Logger log = LoggerFactory.getLogger(EstaticaController.class);

    private EstaticaService estaticaService;

    public EstaticaController(EstaticaService estaticaService) {
        this.estaticaService = estaticaService;
    }

    @PreAuthorize("permitAll()")
    @Override
    @GetMapping("/fuentes/hechos")
    public List<HechoDTO> obternerTodosHechosDeEstatica(
            @RequestParam(name = "lastUpdate", required = false) String updateAt
    ){
        LocalDateTime fechaActualizacion = null;
        if (updateAt != null) {
            fechaActualizacion = LocalDateTime.parse(updateAt);
        }

        return estaticaService.obternerTodosLosHechosDeEstatica(fechaActualizacion);
    }

    @PreAuthorize("permitAll()")
    @Override
    @GetMapping("/fuentes/{id}/hechos")
    public List<HechoDTO> obternerHechosDestatica(
            @PathVariable Long id,
            @RequestParam(name = "lastUpdate", required = false) String updateAt
    ){
        LocalDateTime fechaActualizacion = null;
        if (updateAt != null) {
            fechaActualizacion = LocalDateTime.parse(updateAt);
        }
        return estaticaService.obtenerHechosPorFuente(id, fechaActualizacion);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PostMapping(
            value = "/path",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Long> agregarPath(
            @RequestPart("file") FilePart file,
            @RequestPart("tipoLector") String tipoLectorStr) {

        TipoLector tipoLector;
        try {
            tipoLector = TipoLector.valueOf(tipoLectorStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            log.error("Tipo de lector inválido recibido: {}. Valores válidos: {}", tipoLectorStr, Arrays.toString(TipoLector.values()));
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de lector inválido: " + tipoLectorStr + ". Valores válidos: " + Arrays.toString(TipoLector.values()));
        }


        // Si tu service espera MultipartFile, vas a tener que adaptarlo
        return this.estaticaService.agregarPath(file, tipoLector);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @GetMapping("/test")
    public String test() {
        return "OK!!";
    }
}
