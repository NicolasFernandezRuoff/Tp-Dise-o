package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion;

import lombok.Builder;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Builder
@Data
public class LocalidadInputDTO {
    private String nombre;
    private Long id;
    private MunicipioInputDTO municipio;
}
