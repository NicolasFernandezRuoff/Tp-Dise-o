package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.UbicacionDTO;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class HechoInputDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private CategoriaDTO categoria = new CategoriaDTO();
    private UbicacionDTO ubicacion = new UbicacionDTO();
    private Long idContribuyente;
    private ContribuyenteDTO contribuyente;
    private String fechaAcontecimiento;
    private List<String> multimedia;
}
