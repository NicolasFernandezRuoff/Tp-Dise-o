package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import jakarta.annotation.Resource;
import org.springframework.core.io.InputStreamResource;

import java.io.IOException;

public interface IExportCsvService {
    InputStreamResource loadCategoriasCsv() throws IOException;
    InputStreamResource loadHoraCategoriasCsv() throws IOException;
    InputStreamResource loadProvinciaCategoriasCsv() throws IOException;
    InputStreamResource loadProvinciaColeccionesCsv() throws IOException;
}
