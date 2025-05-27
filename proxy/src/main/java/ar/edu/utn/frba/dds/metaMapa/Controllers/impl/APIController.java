package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.IAPIController;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.services.IAPIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/proxies") // Exponemos nosotros a las agregador
public class APIController implements IAPIController {

    @Autowired
    private IAPIService apiService;

    @Override
    @GetMapping("/hechos")
    public Flux<HechoDTO> obtenerTodosLosHechos(
            @RequestParam(name = "lastUpdate", required = false) String updatedAt
    ){
        LocalDateTime fechaActualizacion = null;
        if (updatedAt != null) {
            fechaActualizacion = LocalDateTime.parse(updatedAt);
        }
        return this.apiService.todosLosHechos(fechaActualizacion);
    }

    @Override
    @GetMapping("/{id}/hechos")
    public Flux<HechoDTO> obtenerHechosAPI(
            @PathVariable Long id,
            @RequestParam(name = "lastUpdate", required = false) String updatedAt,
            @RequestParam(name = "pagina", defaultValue = "1") Integer pagina,
            @RequestParam(name = "pageSize", required = false) Integer pageSize) {

        LocalDateTime fechaActualizacion = null;
        if (updatedAt != null) {
            fechaActualizacion = LocalDateTime.parse(updatedAt);
        }
        return this.apiService.buscarTodos(id, fechaActualizacion , pagina, pageSize);
        //Al hacer un GET de otra API se debe manejar asincronamiente CREO
        // Se le pone como Mono<List<>> ya que Mono es un objeto(Segun Documentacion) y al devolver una lista se le debe agregar el list
        // @RequestParam sirve para setear para por si el valor viene vacio
    }

    @Override
    @GetMapping("/test")
    public String test() {
        System.out.println("Entró al controller TEST");
        return "OK!";
    }

    @Override
    @PatchMapping("/{idFuente}/hechos/{idHecho}")
    public Mono<HechoDTO> patchHecho( // Devulvo el hecho modificado
            @PathVariable Long idFuente,
            @PathVariable Long idHecho
    ){
        return this.apiService.eliminarUnHecho(idFuente,idHecho);
    }


    @Override
    @GetMapping("/{idFuente}/hechos/{idHecho}")
    public Mono<HechoDTO> obtenerHecho(
            @PathVariable Long idFuente,
            @PathVariable Long idHecho
    ){
        return this.apiService.buscarHechoPor(idFuente,idHecho);
    }

}


