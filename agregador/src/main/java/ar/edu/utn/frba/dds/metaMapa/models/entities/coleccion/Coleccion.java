package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioEliminado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="Coleccion")
public class Coleccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true)
    private String titulo;

    @Column(name="descripcion")
    private String descripcion;  // column, ver que tan largo puede ser

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crite_id")
    private CriterioDePertenencia criterioDePertenencia;

    @Transient
    private CriterioDePertenencia criterioBase = new CriterioEliminado(); // Siempre igual

    @Column(name="id_admin")
    private Long idAdmin; // Ya populado? Tabla Admin
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name="coleccion_fuente",
            joinColumns = @JoinColumn(name="coleccion_id", referencedColumnName= "id"),
            inverseJoinColumns = @JoinColumn(name="fuente_id", referencedColumnName = "id")
    )
    private List<Fuente> fuentes;

    @Column(name="algoritmo_consenso")
    private String nombreAlgoritmoConsenso;

    @Transient
    private IAlgoritmoConsenso algoritmoConsenso; // Converter

    public void agregarFuente(Fuente fuente) {
        fuentes.add(fuente);
    }

    public boolean hechoCumpleCriterio(Hecho hecho) {
        return criterioDePertenencia.cumpleCriterio(hecho);
    }

    public void deleteFuente(Fuente fuente) {
        fuentes.removeIf(f -> f.getId().equals(fuente.getId()) && f.getTipoFuente().equals(fuente.getTipoFuente()));
    }
}