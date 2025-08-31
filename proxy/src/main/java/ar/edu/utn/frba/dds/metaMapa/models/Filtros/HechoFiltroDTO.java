package ar.edu.utn.frba.dds.metaMapa.models.Filtros;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HechoFiltroDTO {
    private Long id;
    private String lastUpdate;
    private Integer pagina = 1;
    private Integer pageSize;
    private String categoria;
    private String fechaReporteDesde;
    private String fechaReporteHasta;
    private String fechaAcontecimientoDesde;
    private String fechaAcontecimientoHasta;
    private String ubicacion;

    public LocalDateTime getLastUpdateAsDateTime() {
        if (lastUpdate == null) return null;
        return LocalDateTime.parse(lastUpdate);
    }
}
