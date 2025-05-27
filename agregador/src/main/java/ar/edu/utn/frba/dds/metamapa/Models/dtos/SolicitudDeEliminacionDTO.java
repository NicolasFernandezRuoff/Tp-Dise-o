package ar.edu.utn.frba.dds.metaMapa.models.dtos;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import ar.edu.utn.frba.dds.MetaMapa.personas.Contribuyente;
import ar.edu.utn.frba.dds.MetaMapa.solicitud.CambioDeEstado;
import ar.edu.utn.frba.dds.metaMapa.models.keys.HechoKey;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Builder
@Data
public class SolicitudDeEliminacionDTO {

    @NotNull(message = "El id del hecho es obligatorio")
    private HechoKey hechoKey;

    @Size(min = 500, message = "El motivo de eliminación debe tener al menos 500 caracteres")
    private String motivoDeEliminacion;

//    @NotNull(message = "El id del usuario es obligatorio")
//    private Long idContribuyente;
}
