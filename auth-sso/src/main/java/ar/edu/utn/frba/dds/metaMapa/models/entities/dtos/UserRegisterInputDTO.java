package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.Rol;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRegisterInputDTO {
    private String nombre;
    private String apellido;
    private String email;


    @Size(min = 8, max = 100,
            message = "La clave debe contener al menos 8 caracteres, donde uno sea un símbolo y cuatro dígitos")
    @Pattern(
            regexp = "^(?=.*[0-9]){4}(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$",
            message = "La clave no cumple los requisitos: debe contener al menos 1 número, 1 minúscula, 1 mayúscula y 1 símbolo."
    )
    private String password;
    private Rol rol;
}
