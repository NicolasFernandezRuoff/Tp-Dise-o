package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs;


import ar.edu.utn.frba.dds.metaMapa.models.entities.Permisos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.Rol;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class ContribuyenteDTO {
    private String nombre;
    private String apellido;
    private String email;
    private String contraseña;
    private Rol rol;
    private List<Permisos> permisos;
}
