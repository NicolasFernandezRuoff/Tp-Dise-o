package ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors;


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