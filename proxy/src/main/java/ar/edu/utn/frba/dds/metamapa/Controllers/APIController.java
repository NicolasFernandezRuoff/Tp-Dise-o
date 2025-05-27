package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.IAPIService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/proxies") // Exponemos nosotros a las agregador
public class APIController {
    private IAPIService apiService;

    public APIController(IAPIService apiService){
        this.apiService = apiService;
    }

    @GetMapping("/hechos")
    public Flux<HechoOutputDTO> obtenerTodosLosHechos(
            @RequestParam(name = "lastUpdate", required = false) String updatedAt
    ){
        LocalDateTime fechaActualizacion = null;
        if (updatedAt != null) {
            fechaActualizacion = LocalDateTime.parse(updatedAt);
        }
        return this.apiService.todosLosHechos(fechaActualizacion);
    }

    @GetMapping("/{id}/hechos")
    public Flux<HechoOutputDTO> obtenerHechosAPI(
            @PathVariable Integer id,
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

    @GetMapping("/test")
    public String test() {
        System.out.println("Entró al controller TEST");
        return "OK!";
    }

    @PatchMapping("/{idFuente}/hechos/{idHecho}")
    public Mono<HechoOutputDTO> patchHecho( // Devulvo el hecho modificado
            @PathVariable Integer idFuente,
            @PathVariable Integer idHecho
    ){
        return this.apiService.eliminarUnHecho(idFuente,idHecho);
    }


    @GetMapping("/{idFuente}/hechos/{idHecho}")
    public Mono<HechoOutputDTO> obtenerHecho(
            @PathVariable Integer idFuente,
            @PathVariable Integer idHecho
    ){
        return this.apiService.buscarHechoPor(idFuente,idHecho);
    }

}


