package ar.edu.utn.frba.dds.metaMapa.models.utils;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Ubicacion;

import java.time.LocalDateTime;
import java.util.List;

public class Mapper {
    public static HechoDTO inputToHechoDTO(HechoInputDTO input, List<String> urls) {
        LocalDateTime fechaActualizacion = LocalDateTime.parse(input.getFechaAcontecimiento());
        Categoria categoria = new Categoria(input.getCategoria().getDescripcion());
        Ubicacion ubicacion = new Ubicacion(input.getUbicacion().getLatitud(),input.getUbicacion().getLongitud());
        return HechoDTO.builder()
                .idFuente(1L)
                .idHecho(IdHechosGenerador.generarId())
                .titulo(input.getTitulo())
                .descripcion(input.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .etiquetas(null)
                .fechaAlta(LocalDateTime.now())
                .origen(OrigenHecho.DINAMICA)
                .fechaAcontecimiento(fechaActualizacion)
                .updateAt(LocalDateTime.now())
                .multimedia(urls)
                .eliminado(false)
                .idContribuyente(input.getIdContribuyente())
                .build();
    }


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

    private static Hecho HechoDTOTohecho(HechoDTO hechoDTO){

        Categoria categoria = new Categoria(hechoDTO.getCategoria().getDescripcion());
        Ubicacion ubicacion = new Ubicacion(hechoDTO.getUbicacion().getLatitud(),hechoDTO.getUbicacion().getLongitud());

        return Hecho.builder()
                .id(hechoDTO.getIdHecho())
                .idFuente(hechoDTO.getIdFuente())
                .titulo(hechoDTO.getTitulo())
                .descripcion(hechoDTO.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .etiquetas(hechoDTO.getEtiquetas())
                .fechaAlta(hechoDTO.getFechaAlta())
                .origen(hechoDTO.getOrigen())
                .fechaAcontecimiento(hechoDTO.getFechaAcontecimiento())
                .updateAt(LocalDateTime.now()) // Se modifica cuadno se acepta
                .multimedia(hechoDTO.getMultimedia())
                .idContribuyente(hechoDTO.getIdContribuyente())
                .eliminado(hechoDTO.isEliminado())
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
