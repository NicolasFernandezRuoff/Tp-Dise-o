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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;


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
                .fechaAcontecimiento(parseFechaAcontecimiento(hechoDTO.getFechaAcontecimiento()))
                .fechaAlta(hechoDTO.getFechaAlta())
                .origen(hechoDTO.getOrigen())
                .idFuente(hechoDTO.getIdFuente())
                .eliminado(hechoDTO.isEliminado())
                .multimedia(hechoDTO.getMultimedia())
                .contribuyente(contribuyente)
                .updateAt(LocalDateTime.now()) // Se modifica cuando se acepta
                .build();
    }

    public static Hecho hechoDTOToHecho(HechoDTO hechoDTO, Contribuyente contribuyente, Categoria categoria) {
        Ubicacion ubicacion = factoryUbicacion(hechoDTO.getUbicacion());

        return Hecho.builder()
                .titulo(hechoDTO.getTitulo())
                .descripcion(hechoDTO.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .fechaAcontecimiento(parseFechaAcontecimiento(hechoDTO.getFechaAcontecimiento()))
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
        System.out.println("=== MAPPER: Creando categoría desde HechoInputDTO ===");
        
        // Validar que los campos requeridos no sean null ANTES de acceder a sus propiedades
        if (input.getTitulo() == null || input.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título del hecho es obligatorio");
        }
        if (input.getDescripcion() == null || input.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción del hecho es obligatoria");
        }
        if (input.getCategoria() == null || input.getCategoria().getCategoria() == null) {
            throw new IllegalArgumentException("La categoría del hecho es obligatoria");
        }
        if (input.getUbicacion() == null) {
            throw new IllegalArgumentException("La ubicación del hecho es obligatoria");
        }
        
        System.out.println("Categoría recibida del frontend: " + input.getCategoria().getCategoria());
        
        // Usar el constructor que acepta descripción directamente
        Categoria categoria = new Categoria(input.getCategoria().getCategoria());
        System.out.println("Categoría creada con descripción: " + categoria.getDescripcion());
        
        // Usar la fecha del acontecimiento del input, o la fecha actual si no está presente
        String fechaAcontecimientoStr;
        if (input.getFechaAcontecimiento() != null && !input.getFechaAcontecimiento().trim().isEmpty()) {
            fechaAcontecimientoStr = input.getFechaAcontecimiento();
        } else {
            fechaAcontecimientoStr = LocalDateTime.now().toString();
        }
        
        return HechoDTO.builder()
                .idFuente(1L)
                .idHechoExterno(IdHechosGenerador.generarId())
                .titulo(input.getTitulo())
                .descripcion(input.getDescripcion())
                .categoria(categoria.getDescripcion())
                .ubicacion(input.getUbicacion())
                .fechaAlta(LocalDateTime.now())
                .origen(OrigenHecho.DINAMICA)
                .fechaAcontecimiento(fechaAcontecimientoStr)
                .updateAt(LocalDateTime.now())
                .eliminado(false)
                .idContribuyente(contribuyente != null ? contribuyente.getIdContribuyente() : null)
                .build();
    }

    private static Ubicacion factoryUbicacion(UbicacionDTO ubicacion) {
        if (ubicacion == null) {
            return null;
        }

        // Valores por defecto para cuando los datos no están completos
        String nombrePais = "Desconocido";
        String nombreProvincia = "Desconocido";
        String nombreMunicipio = "Desconocido";
        String nombreLocalidad = "Desconocido";

        // Intentar extraer valores si existen
        try {
            if (ubicacion.getLocalidad() != null) {
                if (ubicacion.getLocalidad().getNombre() != null && !ubicacion.getLocalidad().getNombre().equals("-")) {
                    nombreLocalidad = ubicacion.getLocalidad().getNombre();
                }
                
                if (ubicacion.getLocalidad().getMunicipio() != null) {
                    if (ubicacion.getLocalidad().getMunicipio().getNombre() != null && !ubicacion.getLocalidad().getMunicipio().getNombre().equals("-")) {
                        nombreMunicipio = ubicacion.getLocalidad().getMunicipio().getNombre();
                    }
                    
                    if (ubicacion.getLocalidad().getMunicipio().getProvincia() != null) {
                        if (ubicacion.getLocalidad().getMunicipio().getProvincia().getNombre() != null && !ubicacion.getLocalidad().getMunicipio().getProvincia().getNombre().equals("-")) {
                            nombreProvincia = ubicacion.getLocalidad().getMunicipio().getProvincia().getNombre();
                        }
                        
                        if (ubicacion.getLocalidad().getMunicipio().getProvincia().getPais() != null) {
                            if (ubicacion.getLocalidad().getMunicipio().getProvincia().getPais().getNombre() != null && !ubicacion.getLocalidad().getMunicipio().getProvincia().getPais().getNombre().equals("-")) {
                                nombrePais = ubicacion.getLocalidad().getMunicipio().getProvincia().getPais().getNombre();
                            }
                        }
                    }
                }
            }
        } catch (NullPointerException e) {
            System.err.println("Advertencia: Datos de ubicación incompletos, usando valores por defecto");
        }

        Pais pais = Pais.builder().nombre(nombrePais).build();
        Provincia provincia = Provincia.builder().nombre(nombreProvincia).pais(pais).build();
        Municipio municipio = Municipio.builder().nombre(nombreMunicipio).provincia(provincia).build();
        Localidad localidad = Localidad.builder().nombre(nombreLocalidad).municipio(municipio).build();
        
        return Ubicacion.builder()
                .calle(ubicacion.getCalle() != null && !ubicacion.getCalle().isEmpty() ? ubicacion.getCalle() : "Sin especificar")
                .altura(ubicacion.getAltura() != null ? ubicacion.getAltura() : 0L)
                .latitud(ubicacion.getLatitud())
                .longitud(ubicacion.getLongitud())
                .localidad(localidad)
                .build();
    }

    private static UbicacionDTO factoryUbicacionDTO(Ubicacion ubicacion) {
        if (ubicacion == null || ubicacion.getLocalidad() == null) {
            System.err.println("[MAPPER DINAMICA] Ubicación o localidad es null");
            return UbicacionDTO.builder()
                    .calle(ubicacion != null && ubicacion.getCalle() != null ? ubicacion.getCalle() : "Sin especificar")
                    .altura(ubicacion != null && ubicacion.getAltura() != null ? ubicacion.getAltura() : 0L)
                    .latitud(ubicacion != null && ubicacion.getLatitud() != null ? ubicacion.getLatitud() : "0")
                    .longitud(ubicacion != null && ubicacion.getLongitud() != null ? ubicacion.getLongitud() : "0")
                    .localidad(null)
                    .build();
        }

        // Acceder de manera segura a la jerarquía de ubicación
        try {
            Localidad localidad = ubicacion.getLocalidad();
            Municipio municipio = localidad != null ? localidad.getMunicipio() : null;
            Provincia provincia = municipio != null ? municipio.getProvincia() : null;
            Pais pais = provincia != null ? provincia.getPais() : null;

            PaisDTO paisDTO = PaisDTO.builder()
                    .nombre(pais != null && pais.getNombre() != null ? pais.getNombre() : "Desconocido")
                    .build();

            ProvinciaDTO provinciaDTO = ProvinciaDTO.builder()
                    .nombre(provincia != null && provincia.getNombre() != null ? provincia.getNombre() : "Desconocido")
                    .pais(paisDTO)
                    .build();

            MunicipioDTO municipioDTO = MunicipioDTO.builder()
                    .nombre(municipio != null && municipio.getNombre() != null ? municipio.getNombre() : "Desconocido")
                    .provincia(provinciaDTO)
                    .build();

            LocalidadDTO localidadDTO = LocalidadDTO.builder()
                    .nombre(localidad != null && localidad.getNombre() != null ? localidad.getNombre() : "Desconocido")
                    .municipio(municipioDTO)
                    .build();

            return UbicacionDTO.builder()
                    .calle(ubicacion.getCalle() != null ? ubicacion.getCalle() : "Sin especificar")
                    .altura(ubicacion.getAltura() != null ? ubicacion.getAltura() : 0L)
                    .latitud(ubicacion.getLatitud() != null ? ubicacion.getLatitud() : "0")
                    .longitud(ubicacion.getLongitud() != null ? ubicacion.getLongitud() : "0")
                    .localidad(localidadDTO)
                    .build();
        } catch (NullPointerException e) {
            System.err.println("[MAPPER DINAMICA] Error al extraer datos de ubicación: " + e.getMessage());
            return UbicacionDTO.builder()
                    .calle(ubicacion.getCalle() != null ? ubicacion.getCalle() : "Sin especificar")
                    .altura(ubicacion.getAltura() != null ? ubicacion.getAltura() : 0L)
                    .latitud(ubicacion.getLatitud() != null ? ubicacion.getLatitud() : "0")
                    .longitud(ubicacion.getLongitud() != null ? ubicacion.getLongitud() : "0")
                    .localidad(null)
                    .build();
        }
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
        Categoria categoria = new Categoria(input.getCategoria().getCategoria());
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
        
        // Parsear la fecha manejando diferentes formatos
        LocalDateTime fechaAcontecimiento = parseFechaAcontecimiento(hechoInputDTO.getFechaAcontecimiento());
        
        return HechoPropuesto.builder()
                .titulo(hechoInputDTO.getTitulo())
                .descripcion(hechoInputDTO.getDescripcion())
                .categoria(hechoInputDTO.getCategoria().getCategoria())
                .ubicacion(ubicacion)
                .fechaAcontecimiento(fechaAcontecimiento)
                .idContribuyente(hechoInputDTO.getIdContribuyente())
                .build();
    }

    public static HechoInputDTO hechoPropuestotoHechoInput(HechoPropuesto hechoPropuesto){
        UbicacionDTO ubicacionDTO = MapperDinamica.factoryUbicacionDTO(hechoPropuesto.getUbicacion());
        return HechoInputDTO.builder()
                .titulo(hechoPropuesto.getTitulo())
                .descripcion(hechoPropuesto.getDescripcion())
                .categoria(new CategoriaDTO(hechoPropuesto.getCategoria()))
                .ubicacion(ubicacionDTO)
                .idContribuyente(hechoPropuesto.getIdContribuyente())
                .fechaAcontecimiento(hechoPropuesto.getFechaAcontecimiento().toString())
                .build();
    }

    public static Hecho sobreescribirHecho(Hecho original, HechoPropuesto modificado, Contribuyente contribuyente) {
        Categoria categoria = new Categoria(modificado.getCategoria());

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

    public static Hecho sobreescribirHechoConCategoria(Hecho original, HechoPropuesto modificado, Contribuyente contribuyente, Categoria categoria) {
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

    /**
     * Parsea una fecha que puede venir como LocalDate (YYYY-MM-DD) o LocalDateTime (YYYY-MM-DDTHH:mm:ss)
     * Si viene solo la fecha, se asume hora 00:00:00
     */
    private static LocalDateTime parseFechaAcontecimiento(String fechaStr) {
        if (fechaStr == null || fechaStr.trim().isEmpty()) {
            return LocalDateTime.now();
        }
        
        try {
            // Intentar parsear como LocalDateTime primero
            return LocalDateTime.parse(fechaStr);
        } catch (DateTimeParseException e) {
            try {
                // Si falla, intentar como LocalDate y agregar hora medianoche
                LocalDate fecha = LocalDate.parse(fechaStr);
                return fecha.atStartOfDay();
            } catch (DateTimeParseException e2) {
                // Si tampoco funciona, lanzar excepción con mensaje claro
                throw new IllegalArgumentException("Formato de fecha inválido: '" + fechaStr + 
                    "'. Se espera formato YYYY-MM-DD o YYYY-MM-DDTHH:mm:ss", e2);
            }
        }
    }

}


