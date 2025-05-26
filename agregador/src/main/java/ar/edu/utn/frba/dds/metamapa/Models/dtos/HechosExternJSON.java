package ar.edu.utn.frba.dds.metamapa.Models.dtos;

import lombok.Data;

import java.util.List;

@Data
public class HechosExternJSON {
    private List<models.dtos.HechoDTO> hechosDTO;
}
