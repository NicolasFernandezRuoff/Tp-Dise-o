package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Ubicacion;

import java.time.LocalDateTime;
import java.util.Map;

public class FactoryCriterio {

    // La query sería un clave-valor, clave con el criterio y valor con el valor del mismo
    // p. ej. clave=cateogira, valor=incendio
    static CriterioDePertenencia crear(Map<String, String> query){
        CriterioDePertenencia c = new CriterioSmoke();

        // Para cada entrada del map me devuelve el set de clave-valor
        for(var entry : query.entrySet()){
            String clave = entry.getKey();
            String valor = entry.getValue();

            // Si queremos podemos implementar más filtros combinados con NOT y OR
            // habría que agregar más queries o algo para distinguir entre esos casos
            // por default es AND
            switch (clave){
                case "categoria" -> c.and(new CriterioCategoria(new Categoria(valor)));
                case "titulo" -> c.and(new CriterioTitulo(valor));
                default -> throw new IllegalArgumentException("Ese filtro no existe");
            }

            if(query.containsKey("longitud") && query.containsKey("latitud")){
                String lon = query.get("longitud");
                String lat = query.get("latitud");
                Ubicacion ubi = new Ubicacion(lon, lat);
                c.and(new CriterioUbicacion(ubi));
            }

            if(query.containsKey("fechaInicial") && query.containsKey("fechaFinal")){
                LocalDateTime fechaInicial = LocalDateTime.parse(query.get("fechaInicial"));
                LocalDateTime fechaFinal = LocalDateTime.parse(query.get("fechaFinal"));
                c.and(new CriterioFechaAcontecimiento(fechaInicial, fechaFinal));
            }

        }
        return c;
    }
}
