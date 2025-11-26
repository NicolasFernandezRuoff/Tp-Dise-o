package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

public interface IColeccionController {
    String verUnaColeccion(Long idColeccion, FiltroColeccionDTO filtros, Integer pag, Integer b,Boolean modo,Model model);
    String crear(ColeccionDTO nuevaColeccion, List<Long> fuentesSeleccionadas, RedirectAttributes redirectAttributes);
    String formCreacion(Model model);
}
