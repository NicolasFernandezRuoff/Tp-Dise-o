package ar.edu.utn.frba.dds.metaMapa.models.utils;



import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.contribuyentes.Contribuyente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.*;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO.UbicacionDTO;


import java.time.LocalDateTime;
import java.util.Locale;

public class MapperDinamica {

    public MapperDinamica() {

    }

    public static Hecho hechoDTOToHecho(HechoDTO hechoDTO) {
        Categoria categoria = hechoDTO.getCategoria();
        Ubicacion ubicacion = hechoDTO.getUbicacion();

        return Hecho.builder()
                .titulo(hechoDTO.getTitulo())
                .descripcion(hechoDTO.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .fechaAcontecimiento(hechoDTO.getFechaAcontecimiento())
                .fechaAlta(hechoDTO.getFechaAlta())
                .origen(hechoDTO.getOrigen())
                .idFuente(hechoDTO.getIdFuente())
                .eliminado(hechoDTO.isEliminado())
                .multimedia(hechoDTO.getMultimedia())
                .contribuyente(hechoDTO.getContribuyente())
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
                .idHechoPorFuente(hecho.getId())
                .eliminado(hecho.isEliminado())
                .multimedia(hecho.getMultimedia())
                .contribuyente(hecho.getContribuyente())
                .updateAt(hecho.getUpdateAt())
                .build();
    }


    public static HechoDTO inputToHechoDTO(HechoInputDTO input, Contribuyente contribuyente) {
        LocalDateTime fechaActualizacion = LocalDateTime.now();
        Categoria categoria = new Categoria();
        categoria.setDescripcion(input.getCategoria().getDescripcion());
        Ubicacion ubicacion = factoryUbicacion(input.getUbicacion());
        return HechoDTO.builder()
                .idFuente(1L)
                .idHechoPorFuente(IdHechosGenerador.generarId())
                .titulo(input.getTitulo())
                .descripcion(input.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .fechaAlta(LocalDateTime.now())
                .origen(OrigenHecho.DINAMICA)
                .fechaAcontecimiento(fechaActualizacion)
                .updateAt(LocalDateTime.now())
                .eliminado(false)
                .contribuyente(contribuyente)
                .build();
    }

    private static Ubicacion factoryUbicacion(UbicacionDTO ubicacion) {
        Pais pais = Pais.builder().nombre(ubicacion.getLocalidad().getMunicipio().getProvincia().getPais().getNombre()).build();
        Provincia provincia = Provincia.builder().nombre(ubicacion.getLocalidad().getMunicipio().getProvincia().getNombre()).pais(pais).build();
        Municipio municipio = Municipio.builder().nombre(ubicacion.getLocalidad().getMunicipio().getNombre()).provincia(provincia).build();
        Localidad localidad = Localidad.builder().nombre(ubicacion.getLocalidad().getNombre()).municipio(municipio).build();
        return Ubicacion.builder()
                .calle(ubicacion.getCalle())
                .altura(ubicacion.getAltura())
                .latitud(ubicacion.getLatitud())
                .longitud(ubicacion.getLongitud())
                .localidad(localidad)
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

    public static SolicitudDeModificacion solicitudDeModificacionDTOToSolicitudDeModificacion(SolicitudDeModificacionDTO solicitudDeModificacionDTO, Contribuyente contribuyente) {
        Hecho hechoAModificar = MapperDinamica.hechoDTOToHecho(MapperDinamica.inputToHechoDTO(solicitudDeModificacionDTO.getSolicitudDehecho(), contribuyente));

        return SolicitudDeModificacion.builder()
                .solicitudDehecho(hechoAModificar)
                .estado(solicitudDeModificacionDTO.getEstado())
                .build();
    }

    public static SolicitudDeModificacionDTO solicitudDeModificacionToSolicitudDeModificacionDTO(SolicitudDeModificacion solicitudDeModificacion) {
        HechoInputDTO hechoAModificar = MapperDinamica.hechoToHechoinputDTO(solicitudDeModificacion.getSolicitudDehecho());

        return SolicitudDeModificacionDTO.builder()
                .solicitudDehecho(hechoAModificar)
                .estado(solicitudDeModificacion.getEstado())
                .build();
    }

        public static Hecho sobreescribirHecho(Hecho original, Hecho modificado) {



        return Hecho.builder() //TODO para modificar un hecho hay q que pasarte todo el hecho, en un futuro cuando implementemos base de datos ver si hay un a funcion para que pueda ser parcialmente o si hay que crear otra funcion aparte
                .id(original.getId())
                .idFuente(original.getIdFuente())
                .titulo(modificado.getTitulo())
                .descripcion(modificado.getDescripcion())
                .categoria(modificado.getCategoria())
                .ubicacion(modificado.getUbicacion())
                .fechaAlta(original.getFechaAlta())
                .origen(original.getOrigen())
                .fechaAcontecimiento(original.getFechaAcontecimiento())
                .updateAt(LocalDateTime.now()) // Se modifica cuadno se acepta
                .multimedia(original.getMultimedia())
                .contribuyente(modificado.getContribuyente())
                .eliminado(original.isEliminado())
                .build();
    }

    public static FuenteDTO fuenteToFuenteDTO(Long idFuente, String path, OrigenHecho origenFuente) {
        return FuenteDTO.builder()
                .id(idFuente)
                .path(path)
                .tipoFuente(origenFuente)
                .build();
    }

    public static Contribuyente DTOToContribuyente(ContribuyenteDTO contribuyenteDTO) {
        return Contribuyente.builder()
                .nombre(contribuyenteDTO.getNombre())
                .apellido(contribuyenteDTO.getApellido())
                .email(contribuyenteDTO.getEmail())
                .contraseña(contribuyenteDTO.getContraseña())
                .esAdmin(contribuyenteDTO.isEsAdmin())
                .build();
    }
}


