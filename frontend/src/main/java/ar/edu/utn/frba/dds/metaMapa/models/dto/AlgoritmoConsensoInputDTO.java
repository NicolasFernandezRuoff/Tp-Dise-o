package ar.edu.utn.frba.dds.metaMapa.models.dto;

import ar.edu.utn.frba.dds.metaMapa.models.enums.AlgoritmoConsenso;

import lombok.*;


@Builder
@ToString
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlgoritmoConsensoInputDTO {

    private String nombre;

}