package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.IAPIService;
import ar.edu.utn.frba.dds.metaMapa.services.Impl.APIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/proxy") // Exponemos nosotros a las agregador
public class APIController {
    @Autowired
    private IAPIService apiService;

    @GetMapping("/API/hechos")
    public Mono<List<HechoOutputDTO>> obtenerHechosAPI(
            @RequestParam(name = "pagina", defaultValue = "1") Integer pagina,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        System.out.println("HOLAA CONTROLER");
        return this.apiService.buscarTodos(pagina, pageSize);
        //Al hacer un GET de otra API se debe manejar asincronamiente CREO
        // Se le pone como Mono<List<>> ya que Mono es un objeto(Segun Documentacion) y al devolver una lista se le debe agregar el list
        // @RequestParam sirve para setear para por si el valor viene vacio
    }

    @GetMapping("/API/test")
    public String test() {
        System.out.println("Entró al controller TEST");
        return "OK!";
    }


}


