package ar.edu.utn.frba.dds.metaMapa.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "homePage"; // Renderiza templates/homePage.html
    }
}
