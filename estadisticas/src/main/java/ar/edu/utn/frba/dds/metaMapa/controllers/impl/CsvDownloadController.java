package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ICsvDownloadController;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IExportCsvService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.io.IOException;

@RestController
@RequestMapping("api/estadisticas/csv-export")
public class CsvDownloadController implements ICsvDownloadController {

    private final IExportCsvService exportCsvService;

    public CsvDownloadController(IExportCsvService exportCsvService) {
        this.exportCsvService = exportCsvService;
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/categorias")
    public Mono<ResponseEntity<InputStreamResource>> downloadCsvCategorias() throws IOException {
        InputStreamResource resource = exportCsvService.loadCategoriasCsv();
        return Mono.just(ResponseEntity.ok()
                // Content-Disposition: attachment; filename=archivo.csv refiere a que el contenido se descarga con el nombre predeterminado
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=categorias.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource));
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/hora-categorias")
    public Mono<ResponseEntity<InputStreamResource>> downloadCsvHoraCategorias() throws IOException {
        InputStreamResource resource = exportCsvService.loadHoraCategoriasCsv();
        return Mono.just(ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=hora_categorias.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource));
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/provincia-categorias")
    public Mono<ResponseEntity<InputStreamResource>> downloadCsvProvinciaCategorias() throws IOException {
        InputStreamResource resource = exportCsvService.loadProvinciaCategoriasCsv();
        return Mono.just(ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=provincia_categorias.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource));
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/provincia-colecciones")
    public Mono<ResponseEntity<InputStreamResource>> downloadCsvProvinciaColecciones() throws IOException {
        InputStreamResource resource = exportCsvService.loadProvinciaColeccionesCsv();
        return Mono.just(ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=provincia_colecciones.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource));
    }
}