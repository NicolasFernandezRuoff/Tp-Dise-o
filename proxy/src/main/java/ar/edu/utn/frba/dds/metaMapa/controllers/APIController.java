package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.IAPIService;
import ar.edu.utn.frba.dds.metaMapa.services.Impl.APIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/proxy") // Exponemos nosotros a las agregador
public class APIController {
    @Autowired
    private IAPIService apiService;

    @GetMapping("/{id}/hechos")
    public Mono<List<HechoOutputDTO>> obtenerHechosAPI(
            @PathVariable Integer id,
            @RequestParam(name = "updated_at", required = false) LocalDateTime updatedAt,
            @RequestParam(name = "pagina", defaultValue = "1") Integer pagina,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        return this.apiService.buscarTodos(id,updatedAt,pagina, pageSize);
        //Al hacer un GET de otra API se debe manejar asincronamiente CREO
        // Se le pone como Mono<List<>> ya que Mono es un objeto(Segun Documentacion) y al devolver una lista se le debe agregar el list
        // @RequestParam sirve para setear para por si el valor viene vacio
    }

    @GetMapping("/API/test")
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


}


