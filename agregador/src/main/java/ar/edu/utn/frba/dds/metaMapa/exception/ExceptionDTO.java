package ar.edu.utn.frba.dds.metaMapa.exception;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class ExceptionDTO {
    private String errorName;
    private String msg;

    public ExceptionDTO(String errorName, String msg) {
        this.errorName = errorName;
        this.msg = msg;
    }
}