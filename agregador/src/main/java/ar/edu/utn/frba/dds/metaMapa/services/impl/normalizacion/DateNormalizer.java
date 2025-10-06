package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.InvalidDateException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.List;

@Component
public class DateNormalizer {
    private final List<DateTimeFormatter> dateFormatters = List.of(
            // Día/Mes/Año 4 dígitos, formato casual
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd.MM.yyyy"),
            DateTimeFormatter.ofPattern("d/MM/yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy"),
            DateTimeFormatter.ofPattern("d-M-yyyy"),
            DateTimeFormatter.ofPattern("d.M.yyyy"),

            // Día/Mes/Año 2 dígitos
            new DateTimeFormatterBuilder()
                    .appendPattern("dd.MM.")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("d.M.")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("d.MM.")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("dd.M.")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("d/MM/")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("d/M/")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("dd/MM/")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("dd/M/")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("d-M-")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("dd-M-")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("d-MM-")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),
            new DateTimeFormatterBuilder()
                    .appendPattern("dd-MM-")
                    .appendValueReduced(ChronoField.YEAR, 2, 2, 2000)
                    .toFormatter(),

            // Mes/Día/Año (4 dígitos) – formato americano
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("MM-dd-yyyy"),
            DateTimeFormatter.ofPattern("MM.dd.yyyy")
    );

    public LocalDateTime normalizeDateTime(String date) {
        for (DateTimeFormatter formatter : dateFormatters) {
            try {
                return LocalDateTime.parse(date, formatter);
            } catch (Exception ignored) {
            }
        }
        throw new InvalidDateException(date);
    }

    // Para los que no tienen horas y minutos --> usar regex para detectar esto
    public LocalDate normalizeDate(String date) {
        for (DateTimeFormatter formatter : dateFormatters) {
            try {
                return LocalDate.parse(date, formatter);
            } catch (Exception ignored) {
            }
        }
        throw new InvalidDateException(date);
    }
}
