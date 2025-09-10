package ar.edu.utn.frba.dds.metaMapa.exception;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CategoriaNotFound.class)
    public ResponseEntity<ExceptionDTO> CategoriaNotFound(CategoriaNotFound ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }


    @ExceptionHandler(AlreadyCancelled.class)
    public ResponseEntity<ExceptionDTO> handleAlreadyCancelled(AlreadyCancelled ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ColeccionNotFoundException.class)
    public ResponseEntity<ExceptionDTO> handleColeccionNotFoundException(ColeccionNotFoundException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(HechoNotFoundException.class)
    public ResponseEntity<ExceptionDTO> handleHechoNotFoundException(HechoNotFoundException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(SolicitudNotFoundException.class)
    public ResponseEntity<ExceptionDTO> handleSolicitudNotFoundException(SolicitudNotFoundException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(HechoValidationException.class)
    public ResponseEntity<ExceptionDTO> handleHechoValidationException(HechoValidationException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(FuenteNotFoundException.class)
    public ResponseEntity<ExceptionDTO> handleFuenteNotFoundException(FuenteNotFoundException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(FuenteConflictError.class)
    public ResponseEntity<ExceptionDTO> handleFuenteConflictError(FuenteConflictError ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(HechoAlreadyRequested.class)
    public ResponseEntity<ExceptionDTO> handleHechoAlreadyRequested(HechoAlreadyRequested ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(FuentesNotFound.class)
    public ResponseEntity<ExceptionDTO> handleFuentesNotFound(FuentesNotFound ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

}