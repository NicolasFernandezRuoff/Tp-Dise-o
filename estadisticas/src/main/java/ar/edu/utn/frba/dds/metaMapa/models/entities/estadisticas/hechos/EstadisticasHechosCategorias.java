package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.IEstadistica;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@Entity
@Table(name="estadistica_hechos_categoria")
public class EstadisticasHechosCategorias implements IEstadistica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="cantidad_hechos")
    private Long cantidadHechos;

    @ManyToOne
    @JoinColumn(name="id_categoria", referencedColumnName = "id")
    private Categoria categoria;

    @Column(name="fecha_estadistica")
    private LocalDateTime fechaElaboracion;

    @Override
    public List<Object> getValues() {
        // Orden debe coincidir con getHeaders(): cantidadHechos, categoria, fechaElaboracion (sin id)
        return List.of(
                cantidadHechos,
                categoria != null ? categoria.getNombre() : "",
                fechaElaboracion
        );
    }
}

/*
Cuando hablamos de estadísticas y agregados, nuestro objetivo no es normalizar, sino optimizar consultas, mantener
histórico y simplificar el mantenimiento.

1) Independencia histórica (immutabilidad)
-Una estadística refleja la situación exacta en el momento del cálculo.
-Si usamos FK a Categoria, Provincia o Coleccion, cualquier cambio posterior en esas entidades (renombrar categoría,
mover provincia, eliminar colección) modifica indirectamente nuestros registros históricos, rompiendo la integridad
histórica de los reportes.
-Con desnormalización, los datos se guardan tal cual estaban, garantizando consistencia temporal.

2) Performance y simplicidad en consultas
-Las tablas desnormalizadas eliminan joins innecesarios, crucial para reportes y dashboards con millones de filas.
-Cada consulta puede filtrar, agrupar o sumar directamente sobre columnas simples (categoriaNombre,
provinciaNombre, etc.) sin tocar otras tablas.
-En sistemas OLAP o de agregación masiva, cada join extra puede multiplicar el tiempo de consulta.

3) Menos acoplamiento con el modelo de negocio
-Las entidades Categoria, Provincia o Coleccion pueden evolucionar (cambios de nombre, fusiones, eliminaciones).
-Si la tabla de estadísticas depende de FKs, cada cambio de negocio obliga a migrar o actualizar todas las estadísticas,
aumentando el riesgo de errores.
-Desnormalizar permite que las estadísticas sean autónomas, desacopladas del modelo de negocio actual.

4) Optimización para almacenamiento de agregados
-Las tablas de estadísticas no son transaccionales, son lectura intensiva.
-Tener FK puede generar índices adicionales y bloqueos en inserción masiva, reduciendo performance.
-Desnormalizando, la tabla se vuelve lean, con columnas simples y directas, ideal para inserciones batch.

5) Principio de “Data Warehousing / OLAP”
-En Data Warehousing, las tablas de hechos y agregados siempre se desnormalizan:
-Cada fila almacena la dimensión completa (nombre de categoría, provincia, fecha, etc.).
-Esto permite cálculos rápidos y consistentes, sin depender de relaciones externas.
*/