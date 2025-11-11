package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequestMapping("/hechos")
@RequiredArgsConstructor
public class HechoController {

    private final IColeccionService coleccionesService;
    private final IHechoService hechosService;
    private final ICategoriaService categoriaService;
    private final IUsuarioService usuarioService;
    private final ISolicitudService solicitudesService;


    @GetMapping("/cargaDeHechos")
    public String mostrarFormularioCarga(Model model) {
        List<CategoriaDTO> categorias = categoriaService.getAllCategorias();
        model.addAttribute("categorias", categorias);
        List<ColeccionDTO> colecciones = coleccionesService.buscarTodas(new FiltroColeccionDTO());
        model.addAttribute("colecciones", colecciones);
        return "cargaDeHechos";

    }

    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String registrarNuevoHecho(
            @ModelAttribute HechoInputDTO hechoInputDTO,
            @RequestParam("imagenes") List<MultipartFile> fotos,
            Authentication authentication
    ) {
        try {
            Long id = usuarioService.obtetenerIdUsuario(authentication.getName()); // El email
            hechosService.guardarHecho(hechoInputDTO, fotos, id);
            return "redirect:/";
        } catch (Exception ex) {
            ex.printStackTrace();
            return "redirect:/error/500";
        }
    }
}


