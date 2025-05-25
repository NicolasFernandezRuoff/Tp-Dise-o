package ar.edu.utn.frba.dds.metamapa.Service.imlp;

import ar.edu.utn.frba.dds.MetaMapa.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.Repository.imlp.DinamicaRepository;
import ar.edu.utn.frba.dds.metamapa.Models.Utils.IdHechosGenerador;
import ar.edu.utn.frba.dds.metamapa.Service.IDinamicaSevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.reactive.ReactiveMultipartProperties;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Service
public class DinamicaService  implements IDinamicaSevice {

    @Autowired
    private DinamicaRepository dinamicaRepository;
    @Autowired
    private ReactiveMultipartProperties reactiveMultipartProperties;

    @Override
    public Mono<List<HechoOutputDTO>> obtenerHechos(LocalDateTime fechaActualizacion) {
        System.out.println("Entre a obtenerHechos de la actualizacion " + fechaActualizacion);
        return dinamicaRepository.BuscarHechos(fechaActualizacion);
    }

    @Override
    public Mono<HechoOutputDTO> cargarHecho(HechoInputDTO hecho, List<FilePart> imagenes){
        this.comprobarDatos(hecho);
        List<String> urlMultimedia;// momentaneo hasta implementacion de arriba
        if (imagenes == null || imagenes.isEmpty()) {
            urlMultimedia = null;// Es vacia
        } else {
            urlMultimedia = this.mapearimagenAUrl(imagenes); // las urls de las fotos
        }

        HechoOutputDTO hechoMapeado = this.hechoMapper(hecho, urlMultimedia);
        return this.dinamicaRepository.guardar(hechoMapeado);
    }


    private List<String> mapearimagenAUrl(List<FilePart> imagenes){

        Path pathProyecto = Paths.get("").toAbsolutePath(); // Path de tu pc Para poderr guardarse correctamente
        Path directorioImagenes = pathProyecto.resolve("dinamica//src//main//resources/imagenes");
        String rutaImagenes = directorioImagenes.toFile().getAbsolutePath();


        List<String> rutas  = new ArrayList<>();
        for (FilePart imagen : imagenes) {
            //Integer idImagen = IdHechosGenerador.generarImagen();
            Path directorioImagen = Paths.get(rutaImagenes, imagen.filename());
            // Path directorioImagen = Paths.get(rutaImagenes, String.valueOf(idImagen));
            imagen.transferTo(directorioImagen);
            rutas.add("/2025-tpa-mi-no-grupo-20/dinamica/src/main/resources/imagenes/" + imagen.filename());
        }
        return rutas;
    }

    @Override
    public Mono<HechoOutputDTO> obtenerHechosPorId(Integer idHechos){

        return this.dinamicaRepository.buscarPorId(idHechos)
                .switchIfEmpty(Mono.error(new Exception("No existe el hecho a buscar con el id " + idHechos)));
    }

    @Override
    public Mono<Void> generarSolicitud(HechoInputDTO hecho) {
        contribuyenteValido(hecho.getIdContribuyente());
        return Mono.empty();
    }

    private HechoOutputDTO hechoMapper(HechoInputDTO input, List<String> urls) {

        LocalDateTime fechaActualizacion = LocalDateTime.parse(input.getFechaDeAcontecimiento());

        return HechoOutputDTO.builder()
                .idFuente(1)
                .idHecho(IdHechosGenerador.generarId())
                .titulo(input.getTitulo())
                .descripcion(input.getDescripcion())
                .categoria(input.getCategoria())
                .ubicacion(input.getUbicacion())
                .etiquetas(null)
                .fechaAlta(LocalDateTime.now())
                .origen(OrigenHecho.DINAMICA.name())
                .fechaDeAcontecimiento(fechaActualizacion)
                .multimedia(urls)
                .eliminado(false)
                .updateAt(LocalDateTime.now())
                .idContribuyente(input.getIdContribuyente())
                .build();
    }


    private void comprobarDatos(HechoInputDTO hecho){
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
    }

    private void contribuyenteValido(Integer idContribuyente){
        if(idContribuyente == null){}
       //     throw new ErrorDeAcceso();

        //todo comprobar si
    }
}