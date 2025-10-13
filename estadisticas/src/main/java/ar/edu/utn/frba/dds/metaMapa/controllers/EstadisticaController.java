package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion.ProvinciaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.filtros.FiltroProvinciaYCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.*;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;

@RestController
@RequestMapping("/estadisticas")
public class EstadisticaController {
    @Autowired
    private EstadisticasHechoProvinciaCategoriaService estadisticasHechoProvinciaCategoriaService;
    @Autowired
    private EstadisticasHechoPorCategoriaService estadisticasHechoPorCategoriaService;
    @Autowired
    private EstadisticasHechoPorHoraYCategoriaService estadisticasHechoPorHoraYCategoriaService;
    @Autowired
    private EstadisticasHechoPorProvinciaYColeccionService estadisticasHechoPorProvinciaYColeccionService;
    @Autowired
    private ExportCsvService exportCsvService;

    @Autowired
    private ProvinciaRepository provinciaRepository;


    // ============================== //
    // == HECHOS POR PROVINCIA Y CATEGORIA == //
    // ============================== //

    @GetMapping("/estadisticas/prov-cate")
    public List<EstadisticasHechosProvinciaCategorias> getEstadisticas(@RequestBody List<CategoriaInputDTO> categorias,
                                                                        @RequestBody List<ProvinciaInputDTO> provincias) {
        return this.estadisticasHechoProvinciaCategoriaService.getEstadisticasProvinciaYCategoria(categorias, provincias);
    }

    @PostMapping("/exportar/prov-cate")
    public ResponseEntity<InputStreamResource> exportar(@RequestBody List<CategoriaInputDTO> categorias,
                                                        @RequestBody List<ProvinciaInputDTO> provincias) throws FileNotFoundException {
        List<EstadisticasHechosProvinciaCategorias> datos = estadisticasHechoProvinciaCategoriaService
                .getEstadisticasProvinciaYCategoria(categorias, provincias);


      //  File archivo = exportCsvService.exportar(datos);

/*
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=estadisticas.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new InputStreamResource(new FileInputStream(archivo)));
                */
    return null;
    }

    // ============================== //
    // == HECHOS POR HORA y CATEGORIA ==
    // ============================== //

    @GetMapping("/estadisticas/hora-categoria")
    public List<EstadisticasHechosHoraCategorias> getEstadisticasPorHoraYCategoria(@RequestBody CategoriaInputDTO categoria) {
        return estadisticasHechoPorHoraYCategoriaService.getEstadisticasPorHoraYCategoria(categoria);
    }

    @PostMapping("/exportacion/hora-categoria")
    public ResponseEntity<InputStreamResource> exportar(@RequestBody CategoriaInputDTO categoria) throws FileNotFoundException {
        List<EstadisticasHechosHoraCategorias> datos = this.estadisticasHechoPorHoraYCategoriaService.getEstadisticasPorHoraYCategoria(categoria);

        //File archivo = exportCsvService.exportar(datos);

    /*
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=estadisticas.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new InputStreamResource(new FileInputStream(archivo)));

     */
        return null;
    }

    // ============================== //
    // == HECHOS POR CATEGORIA  == //
    // ============================== //

    @GetMapping("/estadisticas/categoria")
    public List<EstadisticasHechosCategorias> getEstadisticasPorCategoria(@RequestBody CategoriaInputDTO categoria) {
        return this.estadisticasHechoPorCategoriaService.getEstadisticasPorCategoria(categoria);
    }

    @PostMapping("/exportacion/categoria")
    public ResponseEntity<InputStreamResource> exportarEstadisticasPorHora(@RequestBody CategoriaInputDTO categoria) throws FileNotFoundException {
        List<EstadisticasHechosCategorias> datos = estadisticasHechoPorCategoriaService.getEstadisticasPorCategoria(categoria);

       // File archivo = exportCsvService.exportar(datos);
/*
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=estadisticas.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new InputStreamResource(new FileInputStream(archivo)));

 */
        return null;
    }

    // ============================== //
    // == HECHOS POR PROVINCIA POR COLECCION == //
    // ============================== //

    @GetMapping("/estadisticas/coleccion")
    public List<EstadisticasHechosProvinciasColecciones> getEstadisticasPorProvinciaPorColeccion(@RequestBody ColeccionInputDTO coleccion) {
        return this.estadisticasHechoPorProvinciaYColeccionService.getEstadisticasPorProvinciaPorColeccion(coleccion);
    }

    @PostMapping("/exportacion/coleccion")
    public ResponseEntity<InputStreamResource> exportarEstadisticasPorHora(@RequestBody ColeccionInputDTO coleccion) throws FileNotFoundException {
        List<EstadisticasHechosProvinciasColecciones> datos = this.estadisticasHechoPorProvinciaYColeccionService
                                        .getEstadisticasPorProvinciaPorColeccion(coleccion);


        // File archivo = exportCsvService.exportar(datos);
/*
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=estadisticas.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new InputStreamResource(new FileInputStream(archivo)));

 */
        return null;
    }

    // ============================== //
    // ==       PROVINCIAS         == //
    // ============================== //

    @PostMapping("/estadisticas/provincias")
    public void guardarProvincias(@RequestBody List<ProvinciaInputDTO> provincias) {
        List<Provincia> provs = provincias.stream()
                .map(dto -> new Provincia(null, dto.getNombre())) // null para que JPA genere el id
                .toList();

        provinciaRepository.saveAll(provs);

    }
}
