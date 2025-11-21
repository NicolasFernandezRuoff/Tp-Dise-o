package ar.edu.utn.frba.dds.metaMapa.exception;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.*;
import io.sentry.Sentry;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.persistence.RollbackException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.hibernate.tool.schema.spi.CommandAcceptanceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CategoriaNotFound.class)
    public ResponseEntity<ExceptionDTO> CategoriaNotFound(CategoriaNotFound ex) {
        logger.warn(ex.getMessage());
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AlreadyCancelled.class)
    public ResponseEntity<ExceptionDTO> handleAlreadyCancelled(AlreadyCancelled ex) {
        logger.warn(ex.getMessage());
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ColeccionNotFoundException.class)
    public ResponseEntity<ExceptionDTO> handleColeccionNotFoundException(ColeccionNotFoundException ex) {
        logger.warn(ex.getMessage());
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(HechoNotFoundException.class)
    public ResponseEntity<ExceptionDTO> handleHechoNotFoundException(HechoNotFoundException ex) {
        logger.warn(ex.getMessage());
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(SolicitudNotFoundException.class)
    public ResponseEntity<ExceptionDTO> handleSolicitudNotFoundException(SolicitudNotFoundException ex) {
        logger.warn(ex.getMessage());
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
        logger.warn(ex.getMessage());
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(FuenteConflictError.class)
    public ResponseEntity<ExceptionDTO> handleFuenteConflictError(FuenteConflictError ex) {
        logger.warn(ex.getMessage());
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage());
        return new ResponseEntity<>(exDTO, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(HechoAlreadyRequested.class)
    public ResponseEntity<ExceptionDTO> handleHechoAlreadyRequested(HechoAlreadyRequested ex) {
        logger.warn(ex.getMessage());
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(FuentesNotFound.class)
    public ResponseEntity<ExceptionDTO> handleFuentesNotFound(FuentesNotFound ex) {
        logger.warn(ex.getMessage());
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
    public ResponseEntity<ExceptionDTO> handleGeorefException(GeorefException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidDateException.class)
    public ResponseEntity<ExceptionDTO> handleInvalidDateException(InvalidDateException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DateCannotBeNullException.class)
    public ResponseEntity<ExceptionDTO> handleDateCannotBeNullException(DateCannotBeNullException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(LocalidadNotFound.class)
    public ResponseEntity<ExceptionDTO> handleLocalidadNotFound(LocalidadNotFound ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UbicacionCannotBeNullException.class)
    public ResponseEntity<ExceptionDTO> handleUbicacionCannotBeNullException(UbicacionCannotBeNullException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AsyncRequestTimeoutException.class)
    public ResponseEntity<ExceptionDTO> handleAsyncRequestTimeoutException(AsyncRequestTimeoutException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(),
                "La solicitud excedió el tiempo de espera. Esto puede deberse a servicios externos lentos o no disponibles."
        );
        System.err.println("AsyncRequestTimeoutException: La solicitud tardó demasiado tiempo");
        return new ResponseEntity<>(exDTO, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ExceptionDTO> handleRuntimeException(RuntimeException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), 
                ex.getMessage() != null ? ex.getMessage() : "Error interno del servidor"
        );
        // Log del error completo para debugging
        System.err.println("RuntimeException no manejada: " + ex.getMessage());
        ex.printStackTrace();
        return new ResponseEntity<>(exDTO, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionDTO> handleValidationException(MethodArgumentNotValidException ex) {
        StringBuilder mensajes = new StringBuilder();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            if (mensajes.length() > 0) {
                mensajes.append("; ");
            }
            mensajes.append(error.getField()).append(": ").append(error.getDefaultMessage());
        });
        ExceptionDTO exDTO = new ExceptionDTO(
                "ValidationError",
                "Error de validación: " + mensajes.toString()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ExceptionDTO> handleConstraintViolationException(ConstraintViolationException ex) {
        StringBuilder mensajes = new StringBuilder();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            if (mensajes.length() > 0) {
                mensajes.append("; ");
            }
            mensajes.append(violation.getPropertyPath()).append(": ").append(violation.getMessage());
        }
        ExceptionDTO exDTO = new ExceptionDTO(
                "ValidationError",
                "Error de validación: " + mensajes.toString()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDTO> handleGenericException(Exception ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), 
                ex.getMessage() != null ? ex.getMessage() : "Error interno del servidor"
        );
        // Log del error completo para debugging
        System.err.println("Excepción no manejada: " + ex.getMessage());
        ex.printStackTrace();
        return new ResponseEntity<>(exDTO, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}