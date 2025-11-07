package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import ar.edu.utn.frba.dds.metaMapa.models.enums.Permisos;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ContribuyenteDTO {
    private Long idContribuyente;
    private String nombre;
    private String apellido;
    private String email;
    private String contraseña;;
    private Rol rol;
    private List<Permisos> permisos = new ArrayList<>();
}
