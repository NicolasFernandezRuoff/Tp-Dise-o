package ar.edu.utn.frba.dds.metaMapa.services.impl;


import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.IEstadistica;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorHoraYCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticaService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IEstadisticasHechoPorCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IExportCsvService;
import io.sentry.Sentry;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class CsvExportService implements IExportCsvService {
    private static final Logger logger = LoggerFactory.getLogger(CsvExportService.class);

    @Autowired
    private EstadisticaHechosPorCategoriaRepository statsCategoriaRepository;
    @Autowired
    private EstadisticaHechosPorHoraYCategoriaRepository statsHoraCategoriaRepository;
    @Autowired
    private EstadisticaHechosPorProvinciaYCategoriaRepository statsProvinciaCategoriaRepository;
    @Autowired
    private EstadisticaHechosPorProvinciaYColeccionRepository statsProvinciaColeccionRepository;

    @Override
    public InputStreamResource loadCategoriasCsv() throws IOException {
        List<EstadisticasHechosCategorias> statsCategorias = statsCategoriaRepository.findAllLast();
        return new InputStreamResource(
            writeCsv(statsCategorias)
        );
    }

    @Override
    public InputStreamResource loadHoraCategoriasCsv() throws IOException {
        List<EstadisticasHechosHoraCategorias> statsCategorias = statsHoraCategoriaRepository.findAllLast();
        return new InputStreamResource(
                writeCsv(statsCategorias)
        );
    }

    @Override
    public InputStreamResource loadProvinciaCategoriasCsv() throws IOException {
        List<EstadisticasHechosProvinciaCategorias> statsCategorias = statsProvinciaCategoriaRepository.findAllLast();
        return new InputStreamResource(
                writeCsv(statsCategorias)
        );
    }

    @Override
    public InputStreamResource loadProvinciaColeccionesCsv() throws IOException {
        List<EstadisticasHechosProvinciasColecciones> statsCategorias = statsProvinciaColeccionRepository.findAllLast();
        return new InputStreamResource(
                writeCsv(statsCategorias)
        );
    }

    private <T extends IEstadistica> ByteArrayInputStream writeCsv(List<T> statsCategorias) {
        logger.info("Exportando CSV...");
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream(); // Creamos espacio en memoria
        try (CSVPrinter csvPrinter = new CSVPrinter(new PrintWriter(outputStream), CSVFormat.DEFAULT)) {

            if (!statsCategorias.isEmpty()) {
                // Escribimos la fila de headers, gracias Pela por enseñarnos Metaprogramacion
                csvPrinter.printRecord(statsCategorias.get(0).getHeaders());
            }

            // Escribimos cada fila de valores, gracias Pela por enseñarnos Metaprogramacion
            for (T stat : statsCategorias) {
                csvPrinter.printRecord(stat.getValues());
            }

            // Pegamos lo que se escribió en el printer dentro del chorizo de bytes creado
            csvPrinter.flush();
            return new ByteArrayInputStream(outputStream.toByteArray());
        } catch (IOException e) {
            logger.error(e.getMessage());
            Sentry.captureException(e);
            throw new RuntimeException("No se pudo generar el CSV", e);
        }
    }
}