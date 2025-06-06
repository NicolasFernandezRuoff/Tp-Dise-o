package ar.edu.utn.frba.dds.metaMapa.models.utils;

import ar.edu.utn.frba.dds.metaMapa.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.hechoInputDTO.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Ubicacion;

import java.time.LocalDateTime;

public class Mapper {


    public static HechoDTO sobreescribirHechoDTO(HechoDTO original, HechoInputDTO modificado) {
        Categoria categoria = new Categoria(modificado.getCategoria().getDescripcion());
        Ubicacion ubicacion = new Ubicacion(modificado.getUbicacion().getLatitud(),modificado.getUbicacion().getLongitud());

        return HechoDTO.builder()//TODO para modificar un hecho hay q que pasarte todo el hecho, en un futuro cuando implementemos base de datos ver si hay un a funcion para que pueda ser parcialmente o si hay que crear otra funcion aparte
                .idHecho(original.getIdHecho())
                .idFuente(original.getIdFuente())
                .titulo(modificado.getTitulo())
                .descripcion(modificado.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .etiquetas(original.getEtiquetas())
                .fechaAlta(original.getFechaAlta())
                .origen(original.getOrigen())
                .fechaAcontecimiento(original.getFechaAcontecimiento())
                .updateAt(LocalDateTime.now()) // Se modifica cuadno se acepta
                .multimedia(original.getMultimedia())
                .idContribuyente(modificado.getIdContribuyente())
                .eliminado(original.isEliminado())
                .build();
    }


    private HechoDTO mapperHechoToHechoDTO(Hecho hecho){
        return HechoDTO.builder()
                .idHecho(hecho.getId())
                .idFuente(hecho.getIdFuente())
                .titulo(hecho.getTitulo())
                .descripcion(hecho.getDescripcion())
                .categoria(hecho.getCategoria())
                .ubicacion(hecho.getUbicacion())
                .etiquetas(hecho.getEtiquetas())
                .fechaAlta(hecho.getFechaAlta())
                .origen(hecho.getOrigen())
                .fechaAcontecimiento(hecho.getFechaAcontecimiento())
                .updateAt(hecho.getUpdateAt()) // Se modifica cuadno se acepta
                .multimedia(hecho.getMultimedia())
                .idContribuyente(hecho.getIdContribuyente())
                .eliminado(hecho.isEliminado())
                .build();
    }
}
