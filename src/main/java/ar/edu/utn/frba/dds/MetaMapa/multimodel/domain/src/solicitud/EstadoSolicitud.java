package src.solicitud;

import lombok.Getter;
import org.springframework.boot.autoconfigure.SpringBootApplication;

public enum EstadoSolicitud {
    PENDIENTE,
    ACEPTADO,
    CANCELADO
}
