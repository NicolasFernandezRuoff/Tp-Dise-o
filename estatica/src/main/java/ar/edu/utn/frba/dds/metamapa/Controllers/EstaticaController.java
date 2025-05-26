package ar.edu.utn.frba.dds.metamapa.Controllers;

import ar.edu.utn.frba.dds.metamapa.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.Services.impl.EstaticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/api/estatica")
public class EstaticaController {

    @Autowired
    private EstaticaService estaticaService;

    @GetMapping("/hechos")
    public List<HechoOutputDTO> obternerHehcosEstatica(
            @RequestParam(name = "lastUpdate", required = false) String updateAt
    ){
        LocalDateTime fechaActualizacion = null;
        if (updateAt != null) {
            fechaActualizacion = LocalDateTime.parse(updateAt);
        }

        System.out.println("Hola entre a estatica");
        return estaticaService.obternerTodosLosHechosDeEstatica(fechaActualizacion);
    }

    @GetMapping("/{id}/hechos")
    public List<HechoOutputDTO> obternerHehcosEstatica(
            @PathVariable Integer id,
            @RequestParam(name = "lastUpdate", required = false) String updateAt
    ){
        LocalDateTime fechaActualizacion = null;
        if (updateAt != null) {
            fechaActualizacion = LocalDateTime.parse(updateAt);
        }
        return estaticaService.obtenerHechosPorFuente(id, fechaActualizacion);
    }


    //TODO poder pasarle un file
    @PostMapping("/path")
    @ResponseStatus(HttpStatus.CREATED)
    public String agregarPath(
            @RequestParam String path
    ){
        return this.estaticaService.agregarPath(path);
    }


    @GetMapping("/test")
    public String test() {
        return "funciona";
    }
}
