package ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica;

import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;


public class MapperEstatica {
        public static HechoDTO hechoToHechoDTO(Hecho hecho) {
            return HechoDTO.builder()
                    .titulo(hecho.getTitulo())
                    .descripcion(hecho.getDescripcion())
                    .categoria(hecho.getCategoria())
                    .ubicacion(hecho.getUbicacion())
                    .fechaAcontecimiento(hecho.getFechaAcontecimiento())
                    .fechaAlta(hecho.getFechaAlta())
                    .origen(hecho.getOrigen())
                    .idFuente(hecho.getIdFuente())
                    .idHechoPorFuente(hecho.getId())
                    .etiquetas(hecho.getEtiquetas())
                    .eliminado(hecho.isEliminado())
                    .consensuado(hecho.isConsensuado())
                    .multimedia(hecho.getMultimedia())
                    .idContribuyente(hecho.getIdContribuyente())
                    .updateAt(hecho.getUpdateAt())
                    .build();
        }



        public static FuenteDTO fuenteToFuenteDTO(Long idFuente, String path, OrigenHecho origenFuente) {
            return FuenteDTO.builder()
                    .id(idFuente)
                    .path(path)
                    .tipoFuente(origenFuente)
                    .build();
        }
    }


