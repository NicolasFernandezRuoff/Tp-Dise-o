package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ContribuyenteDTO {
    private String nombre;
    private String apellido;
    private String email;
    private String contraseña;
    private boolean esAdmin;
}
