//package ar.edu.utn.frba.dds.metaMapa.services.mappers;
//
//import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.*;
//import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
//
//public class UbicacionMapper {
//    public static Ubicacion toDomain(UbicacionInputDTO ubicacionInputDTO) {
//        return Ubicacion.builder()
//                .latitud(ubicacionInputDTO.getLat())
//                .longitud(ubicacionInputDTO.getLon())
//                .calleAltura(ubicacionInputDTO.getCalleYAltura() != null ? ubicacionInputDTO.getCalleYAltura() : "DESCONOCIDO")
//                .localidad(localidadToDomain(ubicacionInputDTO.getLocalidad()))
//                .build();
//    }
//
//    public static Localidad localidadToDomain(LocalidadInputDTO localidadInputDTO) {
//        if (localidadInputDTO == null) {
//            return null;
//        }
//
//        return Localidad.builder()
//                .nombre(localidadInputDTO.getNombre() != null ? localidadInputDTO.getNombre() : "DESCONOCIDO")
//                .municipio(municipioToDomain(localidadInputDTO.getMunicipio()))
//                .build();
//    }
//
//    public static Municipio municipioToDomain(MunicipioInputDTO municipioInputDTO) {
//        if (municipioInputDTO == null) {
//            return null;
//        }
//        return Municipio.builder()
//                .nombre(municipioInputDTO.getNombre() != null ? municipioInputDTO.getNombre() : "DESCONOCIDO")
//                .provincia(municipioInputDTO.getProvincia() != null ? provinciaToDomain(municipioInputDTO.getProvincia()) : null)
//                .build();
//    }
//
//    public static Provincia provinciaToDomain(ProvinciaInputDTO provinciaInputDTO) {
//        if(provinciaInputDTO == null) {
//            return null;
//        }
//        return Provincia.builder()
//                .nombre(provinciaInputDTO.getNombre() != null ? provinciaInputDTO.getNombre() : "DESCONOCIDO")
//                .pais(paisToDomain(provinciaInputDTO.getPais()))
//                .build();
//    }
//
//    public static Pais paisToDomain(PaisInputDTO paisInputDTO) {
//        if(paisInputDTO == null){
//            return null;
//        }
//        return Pais.builder()
//                .nombre(paisInputDTO.getNombre() != null ? paisInputDTO.getNombre() : "DESCONOCIDO")
//                .build();
//    }
//}