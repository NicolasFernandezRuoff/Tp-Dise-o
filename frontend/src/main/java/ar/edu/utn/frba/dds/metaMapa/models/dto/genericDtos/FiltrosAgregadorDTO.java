package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import lombok.*;

import java.util.List;
import java.util.Optional;


@ToString
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FiltrosAgregadorDTO {
    private List<String> categorias;
    private List<String> titulos;
    private List<String> provincias;
    private List<String> municipios;
    private List<String> localidades;
    private List<Long> fuentes;
    private Long coleccionId;

    @Builder.Default
    private Optional<String> fechaInicio = Optional.empty();
    @Builder.Default
    private Optional<String> fechaFin = Optional.empty();
    
    @Builder.Default
    private Boolean modoCurado = false; // true = curado, false = irrestricto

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
    
    public List<Long> getFuentes() {
        return fuentes == null ? List.of() : fuentes;
    }
    
    public Boolean getModoCurado() {
        return modoCurado != null ? modoCurado : false;
    }
}
