package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class FiltrosDTO {
    private List<String> categorias;
    private List<String> titulos;
    private List<String> provincias;
    private List<String> municipios;
    private List<String> localidades;
    @Getter
    private Optional<String> fechaInicio = Optional.empty();
    @Getter
    private Optional<String> fechaFin = Optional.empty();

    public List<String> getCategorias() {
        return categorias == null ? List.of() : categorias;
    }

    public List<String> getTitulos() {
        return titulos == null ? List.of() : titulos;
    }

    public List<String> getProvincias() {
        return provincias == null ? List.of() : provincias;
    }

    public List<String> getMunicipios() {
        return municipios == null ? List.of() : municipios;
    }

    public List<String> getLocalidades() {
        return localidades == null ? List.of() : localidades;
    }

}