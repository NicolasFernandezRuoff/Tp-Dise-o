package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/internal/ubicacion") // Ruta interna del Frontend
@RequiredArgsConstructor
public class UbicacionController {

    private final IUbicacionService ubicacionService;

    @GetMapping("/municipios")
    public List<MunicipioDTO> getMunicipiosPorProvincia(@RequestParam String provincia) {
        return ubicacionService.getMunicipios(provincia);
    }

    @GetMapping("/localidades")
    public List<LocalidadDTO> getLocalidadesPorMunicipio(@RequestParam String municipio) {
        return ubicacionService.getLocalidades(municipio);
    }
}
