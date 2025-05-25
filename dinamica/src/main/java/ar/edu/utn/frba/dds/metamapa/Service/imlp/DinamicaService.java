package ar.edu.utn.frba.dds.metamapa.Service.imlp;

import ar.edu.utn.frba.dds.MetaMapa.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.Repository.imlp.DinamicaRepository;
import ar.edu.utn.frba.dds.metamapa.Models.Utils.IdHechosGenerador;
import ar.edu.utn.frba.dds.metamapa.Service.IDinamicaSevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
public class DinamicaService  implements IDinamicaSevice {

    @Autowired
    private DinamicaRepository dinamicaRepository;

    @Override
    public Mono<List<HechoOutputDTO>> obtenerHechos(LocalDateTime fechaActualizacion) {
        return dinamicaRepository.BuscarHechos(fechaActualizacion);
    }

    @Override
    public Mono<HechoOutputDTO> cargarHecho(HechoInputDTO hecho, FilePart imagen){
        this.comprobarDatos(hecho, imagen);
        //TODO: transformar la imagen en url
        //TODO: verificar si la persona que lo emite es registrada o no y si ya paso una semana desde la subida()
        Mono<List<String>> urlMultimedia;// momentaneo hasta implementacion de arriba
        System.out.println("ANTES DE LLAMAR A LA FUNCION");
        urlMultimedia = this.mapearimagenAUrl(imagen);
        HechoOutputDTO hechoMapeado = this.hechoMapper(hecho, urlMultimedia);
        return this.dinamicaRepository.guardar(hechoMapeado);
    }


    private Mono<List<String>> mapearimagenAUrl(FilePart imagen){

        Path directorioImagenes = Paths.get("dinamica//src//main//resources/imagenes");
        System.out.println(directorioImagenes.toString());
        String rutaImagenes = directorioImagenes.toFile().getAbsolutePath();
        System.out.println("RUTA DE IMAGEN: " + rutaImagenes);
        System.out.println("IMAGEN: " + imagen);
       List<String> urlMultimedia = new ArrayList<>();
        Path destino = Paths.get(rutaImagenes, imagen.filename());
        System.out.println("Path destino "+ destino.toString());
        return imagen.transferTo(destino).thenReturn(List.of(destino.toString()));

       // for (MultipartFile imagen : imagenes) {
            //try {
              //  System.out.println("Entro al for");
              //  byte[] bytesImagenes  = imagen.getBytes();
              //  Path rutaCompleta = Paths.get(rutaImagenes +"//"+ imagen.getOriginalFilename());
             //   System.out.println(rutaCompleta.toString());
            //    Files.write(rutaCompleta, bytesImagenes);
           //     urlMultimedia.add(rutaCompleta.toString());
          //  } catch (IOException e) {
          //      throw new RuntimeException(e);
         //   }
       // }

       //return urlMultimedia;
    }


    private HechoOutputDTO hechoMapper(HechoInputDTO input, Mono<List<String>> urlsMultimedia) {
        List<String> urls = urlsMultimedia.block();
        return HechoOutputDTO.builder()
                .idFuente(1) // buena hardcodeada bro
                .idHecho(IdHechosGenerador.generarId())
                .titulo(input.getTitulo())
                .descripcion(input.getDescripcion())
                .categoria(input.getCategoria())
                .ubicacion(input.getUbicacion())
                .etiquetas(input.getEtiquetas())
                .fechaAlta(LocalDate.now().atStartOfDay())
                .origen(OrigenHecho.DINAMICA.name())
                .fechaHecho(input.getFechaHecho())
                .multimedia(urls)
                .build();
    }


    private void comprobarDatos(HechoInputDTO hecho,  FilePart imagen){
        if (hecho.getTitulo() == null )
            throw new IllegalArgumentException("El Titulo no puede ser nulo");
        if(hecho.getDescripcion() == null)
            throw new IllegalArgumentException("La Descripcion no puede ser nula");
        if(hecho.getCategoria() == null)
            throw new IllegalArgumentException("La Categoria no puede ser nula");
        if(hecho.getUbicacion() == null)
            throw new IllegalArgumentException("La Ubicacion no puede ser nula");
        if(hecho.getUbicacion().getLongitud() == null)
            throw new IllegalArgumentException("La Longitud de la Ubicacion no puede ser nula");
        if(hecho.getUbicacion().getLatitud() == null)
            throw new IllegalArgumentException("La Latitud de la Ubicacion no puede ser nula");
        if(hecho.getEtiquetas() == null)
            throw new IllegalArgumentException("La Fecha del Hecho no puede ser nula");
    }
}