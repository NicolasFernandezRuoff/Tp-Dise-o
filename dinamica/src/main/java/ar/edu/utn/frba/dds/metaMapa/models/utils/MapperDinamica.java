package ar.edu.utn.frba.dds.metaMapa.models.utils;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.contribuyentes.Contribuyente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicaciones.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.HechoPropuesto;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.*;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO.*;
import java.time.LocalDateTime;


public class MapperDinamica {

    public MapperDinamica() {

    }

    public static Hecho hechoDTOToHecho(HechoDTO hechoDTO, Contribuyente contribuyente) {
        Categoria categoria = new Categoria(hechoDTO.getCategoria());
        Ubicacion ubicacion = factoryUbicacion(hechoDTO.getUbicacion());

        return Hecho.builder()
                .titulo(hechoDTO.getTitulo())
                .descripcion(hechoDTO.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .fechaAcontecimiento(LocalDateTime.parse(hechoDTO.getFechaAcontecimiento()))
                .fechaAlta(hechoDTO.getFechaAlta())
                .origen(hechoDTO.getOrigen())
                .idFuente(hechoDTO.getIdFuente())
                .eliminado(hechoDTO.isEliminado())
                .multimedia(hechoDTO.getMultimedia())
                .contribuyente(contribuyente)
                .updateAt(LocalDateTime.now()) // Se modifica cuando se acepta
                .build();
    }

    public static HechoDTO hechoToHechoDTO(Hecho hecho) {
        UbicacionDTO ubicacion = factoryUbicacionDTO(hecho.getUbicacion());
        return HechoDTO.builder()
                .titulo(hecho.getTitulo())
                .descripcion(hecho.getDescripcion())
                .categoria(hecho.getCategoria().getDescripcion())
                .ubicacion(ubicacion)
                .fechaAcontecimiento(String.valueOf(hecho.getFechaAcontecimiento()))
                .fechaAlta(hecho.getFechaAlta())
                .origen(hecho.getOrigen())
                .idFuente(hecho.getIdFuente())
                .idHechoExterno(hecho.getId())
                .eliminado(hecho.isEliminado())
                .multimedia(hecho.getMultimedia())
                .idContribuyente(hecho.getContribuyente() != null ? hecho.getContribuyente().getIdContribuyente() : null)
                .updateAt(hecho.getUpdateAt())
                .build();
    }


    public static HechoDTO inputToHechoDTO(HechoInputDTO input, Contribuyente contribuyente) {
        LocalDateTime fechaActualizacion = LocalDateTime.now();
        System.out.println("=== MAPPER: Creando categoría desde HechoInputDTO ===");
        System.out.println("Categoría recibida del frontend: " + input.getCategoria().getCategoria());
        Categoria categoria = new Categoria();
        categoria.setDescripcion(input.getCategoria().getCategoria());
        System.out.println("Categoría creada con descripción: " + categoria.getDescripcion());
        return HechoDTO.builder()
                .idFuente(1L)
                .idHechoExterno(IdHechosGenerador.generarId())
                .titulo(input.getTitulo())
                .descripcion(input.getDescripcion())
                .categoria(categoria.getDescripcion())
                .ubicacion(input.getUbicacion())
                .fechaAlta(LocalDateTime.now())
                .origen(OrigenHecho.DINAMICA)
                .fechaAcontecimiento(String.valueOf(fechaActualizacion))
                .updateAt(LocalDateTime.now())
                .eliminado(false)
                .idContribuyente(contribuyente != null ? contribuyente.getIdContribuyente() : null)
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

    private static UbicacionDTO factoryUbicacionDTO(Ubicacion ubicacion) {
        PaisDTO paisDTO = PaisDTO.builder()
                .nombre(ubicacion.getLocalidad().getMunicipio().getProvincia().getPais().getNombre())
                .build();

        ProvinciaDTO provinciaDTO = ProvinciaDTO.builder()
                .nombre(ubicacion.getLocalidad().getMunicipio().getProvincia().getNombre())
                .pais(paisDTO)
                .build();

        MunicipioDTO municipioDTO = MunicipioDTO.builder()
                .nombre(ubicacion.getLocalidad().getMunicipio().getNombre())
                .provincia(provinciaDTO)
                .build();

        LocalidadDTO localidadDTO = LocalidadDTO.builder()
                .nombre(ubicacion.getLocalidad().getNombre())
                .municipio(municipioDTO)
                .build();

        return UbicacionDTO.builder()
                .calle(ubicacion.getCalle())
                .altura(ubicacion.getAltura())
                .latitud(ubicacion.getLatitud())
                .longitud(ubicacion.getLongitud())
                .localidad(localidadDTO)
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

    public static Hecho hechoAModificarDTOToHecho(HechoInputDTO input, Contribuyente contribuyente) {
        Categoria categoria = new Categoria();
        categoria.setDescripcion(input.getCategoria().getCategoria());
        Ubicacion ubicacion = MapperDinamica.factoryUbicacion(input.getUbicacion());

        return Hecho.builder()
                .titulo(input.getTitulo())
                .descripcion(input.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .contribuyente(contribuyente)
                .build();
    }

    public static SolicitudDeModificacion solicitudDeModificacionDTOToSolicitudDeModificacion(SolicitudDeModificacionDTO solicitudDeModificacionDTO, Hecho hecho) {
        HechoPropuesto hechoAModificar = MapperDinamica.hechoInputDTOToHechoPropuesto(solicitudDeModificacionDTO.getSolicitudDehecho());

        return SolicitudDeModificacion.builder()
                .idHecho(hecho)
                .hechoAModificar(hechoAModificar)
                .estado(solicitudDeModificacionDTO.getEstado())
                .build();
    }

    public static SolicitudDeModificacionDTO solicitudDeModificacionToSolicitudDeModificacionDTO(SolicitudDeModificacion solicitudDeModificacion) {
        System.out.print(solicitudDeModificacion);
        HechoInputDTO hechoAModificar = MapperDinamica.hechoPropuestotoHechoInput(solicitudDeModificacion.getHechoAModificar());

        return SolicitudDeModificacionDTO.builder()
                .idHecho(solicitudDeModificacion.getIdHecho().getId())
                .idModificacion(solicitudDeModificacion.getIdSolicitud())
                .solicitudDehecho(hechoAModificar)
                .estado(solicitudDeModificacion.getEstado())
                .build();
    }

    public static HechoPropuesto hechoInputDTOToHechoPropuesto(HechoInputDTO hechoInputDTO){
        Ubicacion ubicacion = MapperDinamica.factoryUbicacion(hechoInputDTO.getUbicacion());
        return HechoPropuesto.builder()
                .titulo(hechoInputDTO.getTitulo())
                .descripcion(hechoInputDTO.getDescripcion())
                .categoria(hechoInputDTO.getCategoria().getCategoria())
                .ubicacion(ubicacion)
                .fechaAcontecimiento(LocalDateTime.parse(hechoInputDTO.getFechaAcontecimiento()))
                .idContribuyente(hechoInputDTO.getIdContribuyente())
                .build();
    }

    public static HechoInputDTO hechoPropuestotoHechoInput(HechoPropuesto hechoPropuesto){
        UbicacionDTO ubicacionDTO = MapperDinamica.factoryUbicacionDTO(hechoPropuesto.getUbicacion());
        return HechoInputDTO.builder()
                .titulo(hechoPropuesto.getTitulo())
                .descripcion(hechoPropuesto.getDescripcion())
                .categoria(new CategoriaDTO(hechoPropuesto.getDescripcion()))
                .ubicacion(ubicacionDTO)
                .idContribuyente(hechoPropuesto.getIdContribuyente())
                .fechaAcontecimiento(hechoPropuesto.getFechaAcontecimiento().toString())
                .build();
    }

    public static Hecho sobreescribirHecho(Hecho original, HechoPropuesto modificado, Contribuyente contribuyente) {
        Categoria categoria = new Categoria();
        categoria.setDescripcion(modificado.getCategoria());

        return Hecho.builder()
                .id(original.getId())
                .idFuente(original.getIdFuente())
                .titulo(modificado.getTitulo())
                .descripcion(modificado.getDescripcion())
                .categoria(categoria)
                .ubicacion(modificado.getUbicacion())
                .fechaAlta(original.getFechaAlta())
                .origen(original.getOrigen())
                .fechaAcontecimiento(original.getFechaAcontecimiento())
                .updateAt(LocalDateTime.now())
                .multimedia(original.getMultimedia())
                .contribuyente(contribuyente)
                .eliminado(original.isEliminado())
                .build();
    }

    public static FuenteDTO fuenteToFuenteDTO(Long idFuente, String path, OrigenHecho origenFuente) {
        return FuenteDTO.builder()
                .idFuente(idFuente)
                .path(path)
                .origen(origenFuente)
                .build();
    }

    public static Contribuyente DTOToContribuyente(ContribuyenteDTO contribuyenteDTO) {
        return Contribuyente.builder()
                .nombre(contribuyenteDTO.getNombre())
                .apellido(contribuyenteDTO.getApellido())
                .email(contribuyenteDTO.getEmail())
                .contraseña(contribuyenteDTO.getContraseña())
                .rol(contribuyenteDTO.getRol())
                .permisos(contribuyenteDTO.getPermisos())
                .build();
    }

}


