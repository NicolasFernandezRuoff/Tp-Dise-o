package ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.Errores;


import lombok.Data;

@Data
public class ErrorDTO {
    private int status;
    private String error;
    private String message;
    private String path;
    private String exception;
    private String stacktrace;
}