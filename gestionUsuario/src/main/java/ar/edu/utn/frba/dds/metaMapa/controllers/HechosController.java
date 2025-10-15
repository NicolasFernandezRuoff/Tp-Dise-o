package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


@Controller
@RequestMapping("/hechos")
@RequiredArgsConstructor
public class HechosController {

    private final IColeccionesService coleccionesService;
    private final IHechoService hechosService;
    private final ICategoriaService categoriaService;
    private final IContribuyenteService contribuyenteService;
    private final ISolicitudesService solicitudesService;

    @GetMapping("/cargaDeHechos")
    public Mono<String> mostrarFormularioCarga(Model model) {
        return categoriaService.obtenerCategorias()
                .collectList() // juntamos todas las categorías
                .flatMap(categorias -> {
                    model.addAttribute("categorias", categorias);

                    return coleccionesService.obtenerColecciones()
                            .collectList()
                            .flatMap(colecciones -> {
                                model.addAttribute("colecciones", colecciones);
                                return Mono.just("cargaDeHechos");
                            });
                });
    }

    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String  registrarNuevoHecho(
            @ModelAttribute HechoInputDTO hechoInputDTO,
            @RequestParam("imagenes") List<MultipartFile> fotos,
            Authentication authentication
    ) {
        Mono<Void> guardarHechoMono;
        try {
            if (authentication != null && authentication.getName() != null) {

                guardarHechoMono = contribuyenteService.obtenerContribuyentePorEmail(authentication.getName())
                        .flatMap(contribuyenteDTO -> {
                            return hechosService.guardarHecho(hechoInputDTO, fotos, contribuyenteDTO.getIdContribuyente());
                        })
                        .then();
            } else {
                guardarHechoMono = hechosService.guardarHecho(hechoInputDTO, fotos, null).then();
            }

            guardarHechoMono.block();
            return "redirect:/"; // Va a ser una redireccion esto al hecho

        } catch (Exception ex) {
            ex.printStackTrace();
            return "redirect:/error/500";
        }
    }

    @PostMapping("/{idHecho}/solicitudes/modificacion")
    public Mono<String> crearUnaSolicitudModificacion(
            @PathVariable Long idHecho,
            @ModelAttribute SolicitudDeModificacionDTO solicitudDeModificacionDTO,
            Authentication authentication
    ) {
        solicitudDeModificacionDTO.setIdHecho(idHecho);
        System.out.println("Solicitud de modificación: " + solicitudDeModificacionDTO);

        HechoInputDTO hecho = solicitudDeModificacionDTO.getSolicitudDehecho();
        if (hecho != null && hecho.getFechaAcontecimiento() != null) {
            String fechaStr = hecho.getFechaAcontecimiento().trim();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate fecha = LocalDate.parse(fechaStr, formatter);
            LocalDateTime fechaHora = fecha.atStartOfDay();
            hecho.setFechaAcontecimiento(fechaHora.toString());
        }

        if (authentication != null && authentication.getName() != null) {
            return contribuyenteService.obtenerContribuyentePorEmail(authentication.getName())
                    .flatMap(contribuyenteDTO -> {
                        // Seteamos el id del contribuyente
                        solicitudDeModificacionDTO.getSolicitudDehecho()
                                .setIdContribuyente(contribuyenteDTO.getIdContribuyente());
                        return solicitudesService.crearSolicitudDeModificacion(solicitudDeModificacionDTO);
                    })
                    // Redirige al home al completar
                    .thenReturn("redirect:/");
        } else {
            // Si no hay usuario autenticado, igual intenta crear la solicitud (sin contribuyente)
            return Mono.just("redirect:/errro/403");
        }
    }
}