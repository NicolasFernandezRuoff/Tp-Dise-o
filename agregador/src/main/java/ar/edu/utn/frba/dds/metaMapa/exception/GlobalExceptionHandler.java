package ar.edu.utn.frba.dds.metaMapa.exception;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.*;
import co.elastic.clients.elasticsearch.nodes.Http;
import io.sentry.Sentry;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.persistence.RollbackException;
import org.hibernate.tool.schema.spi.CommandAcceptanceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Capturador de excepciones de accesos a la bdd
    @ExceptionHandler({SQLException.class, DataAccessException.class})
    public ResponseEntity<ExceptionDTO> handleDatabaseErrors(Exception e) {
        logger.error("Error al conectarse con la base de datos", e);
        Sentry.captureException(e);
        ExceptionDTO exDTO = new ExceptionDTO(
                e.getClass().getSimpleName(),
                e.getMessage());
        return ResponseEntity.status(503).body(exDTO);
    }

    @ExceptionHandler(ExternalMicroserviceException.class)
    public ResponseEntity<ExceptionDTO> handleExternalMicroserviceException(ExternalMicroserviceException e) {
        logger.error("Error al conectarse con la base de datos", e);
        Sentry.captureException(e);
        ExceptionDTO exDTO = new ExceptionDTO(
                e.getClass().getSimpleName(),
                e.getMessage());
        return ResponseEntity.status(503).body(exDTO);
    }

    @ExceptionHandler(CategoryESException.class)
    public ResponseEntity<ExceptionDTO> handleCategoryESException(CategoryESException e) {
        logger.error("Error al sincronizar ElasticSearch con las categorías");
        Sentry.captureException(e);
        ExceptionDTO exDTO = new ExceptionDTO(
                e.getClass().getSimpleName(),
                e.getMessage()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.INTERNAL_SERVER_ERROR);
    }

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
    public ResponseEntity<ExceptionDTO> handleIntegrityViolation(DataIntegrityViolationException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), "Ya existe otro campo con el mismo nombre: campo con UNIQUE CONSTRAINT"
        );
        return new ResponseEntity<>(exDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ExceptionDTO> handleEntityNotFound(EntityNotFoundException ex) {
        ExceptionDTO exDTO = new ExceptionDTO(
                ex.getClass().getSimpleName(), ex.getMessage()
        );
        return new ResponseEntity<>(exDTO, HttpStatus.NOT_FOUND);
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
}