package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioEliminado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.*;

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

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name="colecc_id", referencedColumnName = "id")
    private List<CriterioDePertenencia> criterios = new ArrayList<>();

    @Transient
    private CriterioDePertenencia criterioBase = new CriterioEliminado(); // Siempre igual

    @Column(name="admin_id")
    private Long idAdmin; // Etiqueta a la bdd de auth
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name="coleccion_fuente",
            joinColumns = @JoinColumn(name="coleccion_id", referencedColumnName= "id"),
            inverseJoinColumns = @JoinColumn(name="fuente_id", referencedColumnName = "id")
    )
    private List<Fuente> fuentes;

    @Enumerated(EnumType.STRING)
    @Column(name="algoritmo_consenso", nullable = false)
    private AlgoritmoConsenso algoritmoConsenso;

    @Transient
    private IAlgoritmoConsenso algoritmoConsensoType; // Converter

    public void agregarFuente(Fuente fuente) {
        fuentes.add(fuente);
    }

    public boolean hechoCumpleCriterio(Hecho hecho) {
        // Si no hay criterios, todos los hechos cumplen (vacuous truth)
        if (criterios == null || criterios.isEmpty()) {
            return true;
        }
        return criterios.stream().allMatch(criterio -> criterio.cumpleCriterio(hecho));
    }

    public void deleteFuente(Fuente fuente) {
        fuentes.removeIf(f -> f.getId().equals(fuente.getId()) && f.getTipoFuente().equals(fuente.getTipoFuente()));
    }


}