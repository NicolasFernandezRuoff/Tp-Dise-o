package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionAgregacion;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reactor.core.publisher.Mono;

public interface IColeccionController {
    String verUnaColeccion(Long idColeccion, FiltroColeccionDTO filtros, Model model);
    String crear(ColeccionDTO nuevaColeccion, RedirectAttributes redirectAttributes);
    String formCreacion(Model model);
}
