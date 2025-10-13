package ar.edu.utn.frba.dds.metaMapa.exception;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.persistence.RollbackException;
import org.hibernate.tool.schema.spi.CommandAcceptanceException;
import org.springframework.dao.DataIntegrityViolationException;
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

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleIntegrityViolation(DataIntegrityViolationException ex) {
        return ResponseEntity
                .badRequest()
                .body("Violación de integridad en la base de datos: " + ex.getMostSpecificCause().getMessage());
    }


    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFound(EntityNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Entidad no encontrada: " + ex.getMessage());
    }

    @ExceptionHandler(RollbackException.class)
    public ResponseEntity<String> handleRollbackExcepcion(RollbackException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Se tuvo que hacer un rollback: " + ex.getMessage());
    }

    @ExceptionHandler(NonUniqueResultException.class)
    public ResponseEntity<String> handleNonUniqueResultException(NonUniqueResultException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Hubo más de un resultado para esta query" + ex.getMessage());
    }

    @ExceptionHandler(CommandAcceptanceException.class)
    public ResponseEntity<String> handleCommandAcceptanceException(CommandAcceptanceException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Problema al aceptar o ejecutar un DDL puede ser: violación de constraints o intentar eliminar una tabla con una FK" + ex.getMessage());
    }

    @ExceptionHandler(GeorefException.class)
    public ResponseEntity<String> handleGeorefException(GeorefException ex) {
        return ResponseEntity
                .status(HttpStatus.FAILED_DEPENDENCY)
                .body("algo salio mal en la API georef: " + ex.getMessage());
    }

    @ExceptionHandler(InvalidDateException.class)
    public ResponseEntity<String> handleInvalidDateException(InvalidDateException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("La fecha ingresada tiene un formato inválido");
    }

    @ExceptionHandler(DateCannotBeNullException.class)
    public ResponseEntity<String> handleDateCannotBeNullException(DateCannotBeNullException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("La fecha ingresada es nula");
    }

    @ExceptionHandler(LocalidadNotFound.class)
    public ResponseEntity<String> handleLocalidadNotFound(LocalidadNotFound ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("La localidad no se encontró");
    }

    @ExceptionHandler(UbicacionCannotBeNullException.class)
    public ResponseEntity<String> handleUbicacionCannotBeNullException(UbicacionCannotBeNullException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("La ubicacion no puede ser nula");
    }
}