package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IColeccionesService;
import ar.edu.utn.frba.dds.metaMapa.service.impl.ColeccionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class FrontController {

    private final IColeccionesService coleccionesService;

    @GetMapping("/")
    public Mono<String> home(Model model) {
        return coleccionesService.obtenerColecciones()
                .collectList() // juntamos el Flux en una lista para pasarlo al modelo
                .doOnNext(colecciones -> {
                    model.addAttribute("colecciones", colecciones);
                    if (!colecciones.isEmpty()) {
                        model.addAttribute("coleccionDestacada", colecciones.get(0));
                    }
                })
                .then(Mono.just("homePage"));
    }

    @GetMapping("/administrador")
    public String administrador() {
        return "administrador";
    }

    @GetMapping("/solicitudes/pendientes")
    public String SolicitudesPendientes() {
        return "SolicitudesPendientes";
    }

    @GetMapping("/solicitudes/eliminacion")
    public String SolicitudesEliminacion() {
        return "SolicitudesEliminadas";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/coleccion")
    public String coleccion() {
        return "coleccion";
    }

    @GetMapping("/cargaDeHechos")
    public String cargaDeHechos() {
        return "cargaDeHechos";
    }
    @GetMapping("/contactenos")
    public String contactenos() {
        return "contactenos";
    }

    @GetMapping("/mapa")
    public String mapa() {
        return "mapa";
    }
    @GetMapping("/hechosPorColeccion")
    public String hechosPorColeccion() {
        return "hechosPorColeccion";
    }
}
