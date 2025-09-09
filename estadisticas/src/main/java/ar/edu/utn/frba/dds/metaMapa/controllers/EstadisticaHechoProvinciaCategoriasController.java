package ar.edu.utn.frba.dds.metaMapa.controllers;
/*
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.filtros.FiltroProvinciaYCategoria;
import ar.edu.utn.frba.dds.metaMapa.services.EstadisticaHechoProvinciaCategoriasService;
import ar.edu.utn.frba.dds.metaMapa.services.ExportCsvService;
import jakarta.annotation.Resource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;

@RestController
@RequestMapping("/estadisticas")
public class EstadisticaHechoProvinciaCategoriasController {

    private EstadisticaHechoProvinciaCategoriasController estadisticaHechoProvinciaCategoriasService;
    private ExportCsvService exportCsvService;

    public EstadisticaHechoProvinciaCategoriasController(
            EstadisticaHechoProvinciaCategoriasController estadisticaHechoProvinciaCategoriasService,
            ExportCsvService exportCsvService) {
        this.estadisticaHechoProvinciaCategoriasService = estadisticaHechoProvinciaCategoriasService;
        this.exportCsvService = exportCsvService;
    }

    @PostMapping("/buscar")
    public List<EstadisticasHechosCategorias> buscar(@RequestBody FiltroProvinciaYCategoria filtro) {
        return estadisticaHechoProvinciaCategoriasService.buscar(filtro);
    }

    @PostMapping("/exportar")
    public ResponseEntity<InputStreamResource> exportar(@RequestBody FiltroProvinciaYCategoria filtro) throws FileNotFoundException {
        List<EstadisticasHechosCategorias> datos = estadisticaHechoProvinciaCategoriasService.buscar(filtro);
        File archivo = exportCsvService.exportar(datos);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=estadisticas.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new InputStreamResource(new FileInputStream(archivo)));
    }

}
*/