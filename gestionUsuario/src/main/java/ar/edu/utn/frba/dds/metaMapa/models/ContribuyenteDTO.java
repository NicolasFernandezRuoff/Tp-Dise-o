package ar.edu.utn.frba.dds.metaMapa.models;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ContribuyenteDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String email;
}
