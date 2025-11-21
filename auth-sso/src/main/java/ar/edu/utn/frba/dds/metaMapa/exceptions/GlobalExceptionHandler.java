package ar.edu.utn.frba.dds.metaMapa.exceptions;

import ar.edu.utn.frba.dds.metaMapa.services.impl.RegisterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Este method se activa CADA VEZ que la validación (@Valid) de un @RequestBody falla.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionDTO> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining(", ")); // Los une si hay varios errores

        ExceptionDTO dto = new ExceptionDTO("Validation Error", errors);

        return ResponseEntity.badRequest().body(dto);
    }

    @ExceptionHandler(EmailNotFoundException.class)
    public ResponseEntity<ExceptionDTO> handleEmailNotFoundException(EmailNotFoundException ex) {
        logger.warn(ex.getMessage());
        ExceptionDTO dto = new ExceptionDTO("Email not found", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(dto);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ExceptionDTO> handleEmailAlreadyExistsException(EmailAlreadyExistsException ex) {
        logger.warn(ex.getMessage());
        ExceptionDTO dto = new ExceptionDTO("Email already exists", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(dto);
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ExceptionDTO> handleInvalidPasswordException(InvalidPasswordException ex) {
        ExceptionDTO dto = new ExceptionDTO("Invalid password", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(dto);
    }
}
