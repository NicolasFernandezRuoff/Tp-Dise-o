package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.Rol;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRegisterInputDTO {
    @NotNull(message = "El nombre no puede ser nulo")
    @NotBlank(message = "El nombre no puede estar vacío")
    String nombre;

    @NotNull(message = "El apellido no puede ser nulo")
    @NotBlank(message = "El apellido no puede estar vacío")
    String apellido;

    // --- Validación de Email ---
    @NotNull(message = "El email no puede ser nulo")
    @NotBlank(message = "El email no puede estar vacío")
    // @Email es una validación simple y estándar
    @Email(message = "El formato del email no es válido")
    String email;

    @Size(min = 8, max = 100,
            message = "La clave debe contener al menos 8 caracteres, donde uno sea un símbolo y cuatro dígitos")
    @Pattern(
            regexp = "^(?=.*[0-9]){4}(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$",
            message = "La clave no cumple los requisitos: debe contener al menos 1 número, 1 minúscula, 1 mayúscula y 1 símbolo."
    )
    private String password;
}
