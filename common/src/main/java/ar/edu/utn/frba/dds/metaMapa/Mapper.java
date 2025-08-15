package ar.edu.utn.frba.dds.metaMapa;


import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.externos.DataHechoAPI;
import ar.edu.utn.frba.dds.metaMapa.dtos.hechoInputDTO.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.hechoInputDTO.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdHechosGenerador;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeModificacion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

public class Mapper {

    public Mapper() {

    }

    public static Hecho hechoDTOToHecho(HechoDTO hechoDTO) {
        Categoria categoria = new Categoria(hechoDTO.getCategoria().getDescripcion());
        Ubicacion ubicacion = new Ubicacion(hechoDTO.getUbicacion().getLatitud(), hechoDTO.getUbicacion().getLongitud());

        return Hecho.builder()
                .titulo(hechoDTO.getTitulo())
                .descripcion(hechoDTO.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .fechaAcontecimiento(hechoDTO.getFechaAcontecimiento())
                .fechaAlta(hechoDTO.getFechaAlta())
                .origen(hechoDTO.getOrigen())
                .idFuente(hechoDTO.getIdFuente())
                .id(hechoDTO.getIdHecho())
                .etiquetas(hechoDTO.getEtiquetas())
                .eliminado(hechoDTO.isEliminado())
                .consensuado(hechoDTO.isConsensuado())
                .multimedia(hechoDTO.getMultimedia())
                .idContribuyente(hechoDTO.getIdContribuyente())
                .updateAt(LocalDateTime.now()) // Se modifica cuadno se acepta
                .build();
    }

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
                .idHecho(hecho.getId())
                .etiquetas(hecho.getEtiquetas())
                .eliminado(hecho.isEliminado())
                .consensuado(hecho.isConsensuado())
                .multimedia(hecho.getMultimedia())
                .idContribuyente(hecho.getIdContribuyente())
                .updateAt(hecho.getUpdateAt())
                .build();
    }

    public static Hecho hechoAPItoHecho(DataHechoAPI apiResponse, long idFuente){
        Categoria categoria = new Categoria(apiResponse.getCategoria());
        Ubicacion ubicacion = new Ubicacion(apiResponse.getLatitud(), apiResponse.getLongitud());
        return Hecho.builder()
                .idFuente(idFuente)
                .id(apiResponse.getId())
                .titulo(apiResponse.getTitulo())
                .descripcion(apiResponse.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .etiquetas(null)
                .fechaAcontecimiento(apiResponse.getFecha_hecho())
                .fechaAlta(apiResponse.getCreated_at())
                .origen(OrigenHecho.PROXY)
                .multimedia(null)
                .updateAt(apiResponse.getUpdated_at())
                .eliminado(false)
                .consensuado(true)
                .build();
    }

    public static HechoDTO inputToHechoDTO(HechoInputDTO input) {
        LocalDateTime fechaActualizacion = LocalDateTime.now();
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
                .eliminado(false)
                .consensuado(true)
                .idContribuyente(input.getIdContribuyente())
                .build();
    }

    public static HechoInputDTO hechoToHechoinputDTO(Hecho hecho) {
        CategoriaDTO categoriaDTO = new CategoriaDTO(hecho.getCategoria().getDescripcion());

        return HechoInputDTO.builder()
                .titulo(hecho.getTitulo())
                .descripcion(hecho.getDescripcion())
                .categoria(categoriaDTO)
                .build();
    }

    public static SolicitudDeModificacion solicitudDeModificacionDTOToSolicitudDeModificacion(SolicitudDeModificacionDTO solicitudDeModificacionDTO) {
        Hecho hechoAModificar = Mapper.hechoDTOToHecho(Mapper.inputToHechoDTO(solicitudDeModificacionDTO.getSolicitudDehecho()));

        return SolicitudDeModificacion.builder()
                .idHecho(solicitudDeModificacionDTO.getIdHecho())
                .idModificacion(solicitudDeModificacionDTO.getIdModificacion())
                .solicitudDehecho(hechoAModificar)
                .estado(solicitudDeModificacionDTO.getEstado())
                .build();
    }

    public static SolicitudDeModificacionDTO solicitudDeModificacionToSolicitudDeModificacionDTO(SolicitudDeModificacion solicitudDeModificacionDTO) {
        HechoInputDTO hechoAModificar = Mapper.hechoToHechoinputDTO(solicitudDeModificacionDTO.getSolicitudDehecho());

        return SolicitudDeModificacionDTO.builder()
                .idHecho(solicitudDeModificacionDTO.getIdHecho())
                .idModificacion(solicitudDeModificacionDTO.getIdModificacion())
                .solicitudDehecho(hechoAModificar)
                .estado(solicitudDeModificacionDTO.getEstado())
                .build();
    }

        public static Hecho sobreescribirHecho(Hecho original, Hecho modificado) {
        Categoria categoria = new Categoria(modificado.getCategoria().getDescripcion());
        Ubicacion ubicacion = new Ubicacion(modificado.getUbicacion().getLatitud(),modificado.getUbicacion().getLongitud());

        return Hecho.builder() //TODO para modificar un hecho hay q que pasarte todo el hecho, en un futuro cuando implementemos base de datos ver si hay un a funcion para que pueda ser parcialmente o si hay que crear otra funcion aparte
                .id(original.getId())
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
                .consensuado(original.isConsensuado())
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


