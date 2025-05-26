package ar.edu.utn.frba.dds.metamapa.exceptions.ErrorHandler.Errores;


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