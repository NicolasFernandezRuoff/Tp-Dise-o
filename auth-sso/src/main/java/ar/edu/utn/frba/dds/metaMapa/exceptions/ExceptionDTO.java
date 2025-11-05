package ar.edu.utn.frba.dds.metaMapa.exceptions;

import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class ExceptionDTO {
    private String error;
    private String message;
}
