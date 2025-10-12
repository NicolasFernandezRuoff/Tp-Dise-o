package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IFuenteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Controller
@RequestMapping("/administrador")
@RequiredArgsConstructor
public class AdministradorController {
    private final IFuenteService fuenteService;

    @GetMapping
    public String administrador() {
        return "administrador";
    }

    @PostMapping(value = "/crearFuente", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<String> crearFuente(
            @ModelAttribute FuenteDTO fuenteDTO,
            @RequestPart(name = "archivo", required = false) FilePart archivo
    ){
        this.fuenteService.crearFuente(fuenteDTO, archivo);

        return fuenteService.crearFuente(fuenteDTO, archivo)
                .then(Mono.just("redirect:/administrador"));
    }
}
