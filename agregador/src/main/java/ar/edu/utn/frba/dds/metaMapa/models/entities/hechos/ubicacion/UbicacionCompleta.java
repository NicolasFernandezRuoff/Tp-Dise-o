package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UbicacionCompleta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String calleAltura;

    private String latitud;

    private String longitud;

    // Campos geográficos completos - todos al mismo nivel
    private String localidad;

    private String municipio;

    private String provincia;

    private String pais;

    // Constructor para coordenadas básicas
    public UbicacionCompleta(String latitud, String longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    // Constructor completo para normalización
    public UbicacionCompleta(String latitud, String longitud, String calleAltura, 
                         String localidad, String municipio, String provincia, String pais) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.calleAltura = calleAltura;
        this.localidad = localidad;
        this.municipio = municipio;
        this.provincia = provincia;
        this.pais = pais;
    }
}
