package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.EstaticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;


@RestController
@RequestMapping("/api/estatica")
public class EstaticaController {

    @Autowired
    private EstaticaService estaticaService;

    @GetMapping("/hechos")
    public List<HechoOutputDTO> obternerHehcosEstatica(
    ){
        return estaticaService.obternerTodosLosHechosDeEstatica();
    }

    @GetMapping("/test")
    public String test() {
        System.out.println("entró al test");
        return "funciona";
    }
}
