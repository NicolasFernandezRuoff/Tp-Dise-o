package ar.edu.utn.frba.dds.metaMapa.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontController {

    @GetMapping("/")
    public String home() {
        return "homePage";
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
