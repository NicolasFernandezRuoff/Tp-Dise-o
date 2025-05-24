package ar.edu.utn.frba.dds.metamapa.Controller;


import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.Service.IDinamicaSevice;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Controller;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequestMapping("/api/dinamica")
public class DinamicaController {

    @Autowired
    private IDinamicaSevice dinamicaService;

    @GetMapping
    @RequestMapping("/hechos")
    public Mono<List<HechoOutputDTO>> obtenerHechos(
            @PathVariable Integer id,
            @RequestParam(name = "lastUpdate", required = false) String updateAt){
        return this.dinamicaService.obtenerHechos();
    }

    @PostMapping
    @RequestMapping("/hechos")
    public Mono<HechoOutputDTO> crearHecho(
            @RequestPart(name = "hecho") HechoInputDTO hecho,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> imagenes // para cargar imagenes de forma dinamica
    ){
        System.out.println("Creando Hecho");
        return this.dinamicaService.cargarHecho(hecho, imagenes);
    }

    // NO IDs
    // No Tipo de fuente
    // Fechas dce update y fechas pasadas
}
