package ar.edu.utn.frba.dds.metaMapa.models.dto;

import ar.edu.utn.frba.dds.metaMapa.models.enums.ModoNavegacion;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FiltroColeccionDTO {
    List<String> categorias;
    List<String> titulos;
    List<String> provincias;
    List<String> municipios;
    List<String> localidades;
    String fechaInicio;
    String fechaFin;
    // ModoNavegacion modo = ModoNavegacion.IRRESTRICTOS;
    @JsonIgnore // <--- AGREGÁ ESTO
    List<Long> idFuentes;
}
