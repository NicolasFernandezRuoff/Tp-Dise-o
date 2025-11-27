package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRegisterOutputDTO {
    private String nombre;
    private String apellido;
    private String email;
    private String rol;
    private Long id;
}

