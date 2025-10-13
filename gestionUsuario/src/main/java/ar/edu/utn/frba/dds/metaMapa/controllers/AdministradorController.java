package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IFuenteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/administrador")
@RequiredArgsConstructor
public class AdministradorController {
    private final IFuenteService fuenteService;

    @GetMapping
    public String administrador() {
        return "administrador";
    }

    // Para formularios (multipart/form-data)
    @PostMapping(value = "/crearFuente", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String crearFuenteForm(
            @ModelAttribute FuenteDTO fuenteDTO,
            @RequestParam("archivo") MultipartFile archivo,
            Model model) {
        try {

            fuenteService.crearFuente(fuenteDTO, archivo).block();
            return "redirect:/administrador";

        } catch (Exception ex) {
            ex.printStackTrace();
            model.addAttribute("mensaje", "Ocurrió un error al crear la fuente: " + ex.getMessage());
            return "error/500"; // ← Thymeleaf buscará templates/error/500.html
        }
    }

}
