package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;

public class HechoMapper {
    // Cambio de Mono<Hecho> a Hecho, no tiene sentido que sea reactivo aca (?!)
    public static Hecho toDomain(HechoDTO hechoDTO) {
        return Hecho.builder()
                .id(hechoDTO.getIdHechoAgregacion())
                .idHechoPorFuente(hechoDTO.getIdHechoPorFuente())
                .idFuente(hechoDTO.getIdFuente())
                .descripcion(hechoDTO.getDescripcion())
                .titulo(hechoDTO.getTitulo())
                .categoria(hechoDTO.getCategoria())
                .etiquetas(hechoDTO.getEtiquetas())
                .multimedia(hechoDTO.getMultimedia())
                .ubicacion(hechoDTO.getUbicacion())
                .origen(hechoDTO.getOrigen())
                .fechaAcontecimiento(hechoDTO.getFechaAcontecimiento())
                .fechaAlta(hechoDTO.getFechaAlta())
                .build();
    }

    public static HechoDTO toDTO(Hecho hecho) {
        // Cambio de Mono<HechoDTO> a HechoDTO, no tiene sentido que sea reactivo aca (?!)
        return HechoDTO.builder()
                .idHechoAgregacion(hecho.getId())
                .idHechoPorFuente(hecho.getIdHechoPorFuente())
                .idFuente(hecho.getIdFuente())
                .descripcion(hecho.getDescripcion())
                .titulo(hecho.getTitulo())
                .categoria(hecho.getCategoria())
                .etiquetas(hecho.getEtiquetas())
                .multimedia(hecho.getMultimedia())
                .ubicacion(hecho.getUbicacion())
                .origen(hecho.getOrigen())
                .fechaAcontecimiento(hecho.getFechaAcontecimiento())
                .fechaAlta(hecho.getFechaAlta())
                .eliminado(hecho.isEliminado())
                .build();
    }
}
