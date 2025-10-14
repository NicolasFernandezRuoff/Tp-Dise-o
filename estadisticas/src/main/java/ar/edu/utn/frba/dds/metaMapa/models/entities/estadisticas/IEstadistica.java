package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public interface IEstadistica {

    default List<String> getHeaders() {
        return Arrays.stream(this.getClass().getDeclaredFields())
                .map(f -> {
                    String name = f.getName();
                    name = name.replaceAll("([A-Z])", " $1");
                    name = name.substring(0, 1).toUpperCase() + name.substring(1);
                    return name.trim();
                })
                .filter(fieldName -> !fieldName.equals("id"))
                .toList();
    }

    List<Object> getValues();

}
