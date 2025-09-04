package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.IEstaticaController;
import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.Path;
import ar.edu.utn.frba.dds.metaMapa.services.impl.EstaticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/api/estaticas/fuentes")
public class EstaticaController implements IEstaticaController {

    @Autowired
    private EstaticaService estaticaService;

    @Override
    @GetMapping("/hechos")
    public List<HechoDTO> obternerTodosHechosDeEstatica(
            @RequestParam(name = "lastUpdate", required = false) String updateAt
    ){
        LocalDateTime fechaActualizacion = null;
        if (updateAt != null) {
            fechaActualizacion = LocalDateTime.parse(updateAt);
        }

        return estaticaService.obternerTodosLosHechosDeEstatica(fechaActualizacion);
    }

    @Override
    @GetMapping("/{id}/hechos")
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


    @Override
    @PostMapping("/path")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<String> agregarPath(@RequestBody Path pathIn) {
        return this.estaticaService.agregarPath(pathIn.getPath(), pathIn.getTipoLector());
    }


    @Override
    @GetMapping("/test")
    public String test() {
        return "funciona";
    }
}
