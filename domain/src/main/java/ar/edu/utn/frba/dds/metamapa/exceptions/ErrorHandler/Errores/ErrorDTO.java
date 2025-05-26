package ar.edu.utn.frba.dds.MetaMapa.exceptions.ErrorHandler.Errores;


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