package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.INormalizadorHecho;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.utils.HechoNormalizationUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
/*
/**
 * Normalizador para validar y estandarizar las fechas de los hechos.
 * Valida que las fechas sean coherentes y las normaliza a un formato estándar.
 */
/*


 /*
//@Component
//public class NormalizadorFecha implements INormalizadorHecho {
//
//    private final List<DateTimeFormatter> formatosFechaPermitidos;
//
//    public NormalizadorFecha() {
//        this.formatosFechaPermitidos = inicializarFormatosFecha();
//    }
//
//    @Override
//    public Hecho normalizar(Hecho hecho) {
//        if (hecho == null) {
//            return hecho;
//        }
//
//        LocalDateTime fechaAcontecimientoNormalizada = normalizarFecha(hecho.getFechaAcontecimiento());
//        LocalDateTime fechaAltaNormalizada = normalizarFecha(hecho.getFechaAlta());
//        LocalDateTime updateAtNormalizado = normalizarFecha(hecho.getUpdateAt());
//
//        // Logear advertencias si hay fechas nulas
//        if (fechaAcontecimientoNormalizada == null) {
//            System.out.println("ADVERTENCIA: Fecha de acontecimiento nula en hecho ID: " + hecho.getId() + " - Asignando null");
//        }
//        if (fechaAltaNormalizada == null) {
//            System.out.println("ADVERTENCIA: Fecha de alta nula en hecho ID: " + hecho.getId() + " - Asignando null");
//        }
//
//        // Solo logear advertencias si hay incoherencias
//        if (!validarCoherenciaFechas(fechaAcontecimientoNormalizada, fechaAltaNormalizada, updateAtNormalizado)) {
//            System.out.println("ADVERTENCIA: Fechas incoherentes en hecho ID: " + hecho.getId() +
//                             " - Fecha acontecimiento: " + fechaAcontecimientoNormalizada +
//                             ", Fecha alta: " + fechaAltaNormalizada);
//        }
//
//        // Validar rangos de fechas pero NO cambiarlas
//        if (!esFechaValida(fechaAcontecimientoNormalizada)) {
//            System.out.println("ADVERTENCIA: Fecha de acontecimiento fuera de rango en hecho ID: " +
//                             hecho.getId() + " - Fecha: " + fechaAcontecimientoNormalizada);
//        }
//
//        // Usar utilidad eficiente que evita crear objetos innecesarios
//        return HechoNormalizationUtils.actualizarHechoConCambios(
//            hecho,
//            null, // No cambiar descripcion
//            null, // No cambiar categoria
//            null, // No cambiar ubicacion
//            fechaAcontecimientoNormalizada,
//            fechaAltaNormalizada,
//            updateAtNormalizado
//        );
//    }
//
//
//
//    private LocalDateTime normalizarFecha(LocalDateTime fecha) {
//        if (fecha == null) {
//            return null;
//        }
//
//        // Solo normalizar el formato (segundos y nanosegundos a 0 para estandarizar)
//        // RESPETAMOS la fecha original sin cambiarla arbitrariamente
//        return fecha.withSecond(0).withNano(0);
//    }
//
//    /**
//     * Valida si una fecha está en un rango razonable sin modificarla.
//     * Útil para logging o alertas, pero no cambia la fecha.
//     */
//
///*
//    private boolean esFechaValida(LocalDateTime fecha) {
//        if (fecha == null) {
//            return true; // null es válido
//        }
//
//        LocalDateTime fechaMinima = LocalDateTime.of(1800, 1, 1, 0, 0); // Más permisivo
//        LocalDateTime fechaMaxima = LocalDateTime.now().plusYears(10); // Permitir eventos futuros como predicciones volcánicas
//
//        return !fecha.isBefore(fechaMinima) && !fecha.isAfter(fechaMaxima);
//    }
//
//    private boolean validarCoherenciaFechas(LocalDateTime fechaAcontecimiento,
//                                          LocalDateTime fechaAlta,
//                                          LocalDateTime updateAt) {
//        if (fechaAcontecimiento == null || fechaAlta == null) {
//            return true; // No se puede validar coherencia sin fechas
//        }
//
//        // La fecha de alta no puede ser anterior a la fecha del acontecimiento
//        // (permitir cierta flexibilidad para hechos reportados el mismo día)
//        if (fechaAlta.toLocalDate().isBefore(fechaAcontecimiento.toLocalDate())) {
//            return false;
//        }
//
//        // Si existe updateAt, debe ser posterior o igual a fechaAlta
//        if (updateAt != null && updateAt.isBefore(fechaAlta)) {
//            return false;
//        }
//
//        return true;
//    }
//
//
//    private boolean fechasIguales(LocalDateTime fecha1, LocalDateTime fecha2) {
//        if (fecha1 == null && fecha2 == null) return true;
//        if (fecha1 == null || fecha2 == null) return false;
//        return fecha1.equals(fecha2);
//    }
//
//    private List<DateTimeFormatter> inicializarFormatosFecha() {
//        List<DateTimeFormatter> formatos = new ArrayList<>();
//
//        // Formatos con fecha y hora
//        formatos.add(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
//        formatos.add(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
//        formatos.add(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
//        formatos.add(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
//        formatos.add(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//        formatos.add(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
//        formatos.add(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"));
//        formatos.add(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"));
//
//        // Formatos ISO
//        formatos.add(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
//        formatos.add(DateTimeFormatter.ISO_DATE_TIME);
//
//        return formatos;
//    }
//
//    /**
//     * Método utilitario para parsear una fecha desde string con múltiples formatos
//     */
//    public LocalDateTime parsearFecha(String fechaString) {
//        if (fechaString == null || fechaString.trim().isEmpty()) {
//            return null;
//        }
//
//        String fechaLimpia = fechaString.trim();
//
//        for (DateTimeFormatter formato : formatosFechaPermitidos) {
//            try {
//                return LocalDateTime.parse(fechaLimpia, formato);
//            } catch (DateTimeParseException e) {
//                // Continuar con el siguiente formato
//            }
//        }
//
//        // Si no se pudo parsear con ningún formato, devolver null
//        return null;
//    }
//
//}
