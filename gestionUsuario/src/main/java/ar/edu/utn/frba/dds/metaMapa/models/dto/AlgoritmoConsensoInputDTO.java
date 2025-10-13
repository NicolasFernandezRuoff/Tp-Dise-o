package ar.edu.utn.frba.dds.metaMapa.models.dto;

import ar.edu.utn.frba.dds.metaMapa.models.enums.AlgoritmoConsenso;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlgoritmoConsensoInputDTO {

    private AlgoritmoConsenso algoritmoConsenso;

}