package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IFuenteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(value = "/crearFuente", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String crearFuenteForm(
            @ModelAttribute FuenteDTO fuenteDTO,
            @RequestParam(name = "archivo", required = false) MultipartFile archivo,
            RedirectAttributes redirectAttributes) {
        try {
            System.out.println("Archivo recibido: " + (archivo != null ? archivo.getOriginalFilename() : "null"));

            fuenteService.crearFuente(fuenteDTO, archivo).block();
            // Los busque en interneto y estan re facheros
            redirectAttributes.addFlashAttribute("alertaTipo", "success");
            redirectAttributes.addFlashAttribute("alertaMensaje", "Fuente creada correctamente.");
            return "redirect:/administrador";

        } catch (Exception ex) {
            ex.printStackTrace();
            // Los busque en interneto y estan re facheros
            redirectAttributes.addFlashAttribute("alertaTipo", "danger");
            redirectAttributes.addFlashAttribute("alertaMensaje", "Error al crear la fuente: " + ex.getMessage());
            return "redirect:/administrador"; }
    }
}