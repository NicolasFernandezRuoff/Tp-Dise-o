package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.FuenteOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

public class HechoMapper {
//    public static Hecho toDomain(HechoInputDTO hechoDTO, Fuente fuente, Categoria categoria) {
//        return Hecho.builder()
//                .idPorFuente(hechoDTO.getIdHechoExterno())
//                .fuente(fuente)
//                .descripcion(hechoDTO.getDescripcion())
//                .titulo(hechoDTO.getTitulo())
//                .categoria(categoria)
//                .etiquetas(hechoDTO.getEtiquetas())
//                .multimedia(hechoDTO.getMultimedia())
//                .ubicacion(UbicacionMapper.toDomain(hechoDTO.getUbicacion()))
//                .fechaAcontecimiento(hechoDTO.getFechaAcontecimiento())
//                .fechaAlta(hechoDTO.getFechaAlta())
//                .build();
//    }

    public static HechoOutputDTO toDTO(Hecho hecho) {
        return HechoOutputDTO.builder()
                .id(hecho.getId())
                .idHechoExterno(hecho.getIdPorFuente())
                .fuenteDTO(FuenteOutputDTO.builder()
                                .tipoFuente(hecho.getFuente().getTipoFuente())
                                        .id(hecho.getFuente().getId())
                                                .build())
                .descripcion(hecho.getDescripcion())
                .titulo(hecho.getTitulo())
                .categoria(CategoriaOutputDTO.builder()
                        .categoria(hecho.getCategoria().getDescripcion())
                        .id(hecho.getCategoria().getId())
                        .build())
                .etiquetas(hecho.getEtiquetas())
                .multimedia(hecho.getMultimedia())
                .ubicacion(hecho.getUbicacion())
                .fechaAcontecimiento(hecho.getFechaAcontecimiento())
                .fechaAlta(hecho.getFechaAlta())
                .eliminado(hecho.isEliminado())
                .build();
    }
}
