package ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name="ubicacion_completa")
public class UbicacionCompleta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String calleAltura;

    @Column
    private String latitud;

    @Column
    private String longitud;

    // Campos geográficos completos - todos al mismo nivel
    @Column
    private String localidad;

    @Column
    private String municipio;

    @Column
    private String provincia;

    @Column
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
