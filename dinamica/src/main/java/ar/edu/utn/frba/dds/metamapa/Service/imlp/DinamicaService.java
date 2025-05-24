package ar.edu.utn.frba.dds.metamapa.Service.imlp;

import ar.edu.utn.frba.dds.MetaMapa.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.Repository.DinamicaRepository;
import ar.edu.utn.frba.dds.metamapa.Models.Utils.IdHechosGenerador;
import ar.edu.utn.frba.dds.metamapa.Service.IDinamicaSevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class DinamicaService  implements IDinamicaSevice {
    @Autowired
    private DinamicaRepository dinamicaRepository;

    @Override
    public Mono<List<HechoOutputDTO>> obtenerHechos() {

        return Mono.empty();
    }

    @Override
    public Mono<HechoOutputDTO> cargarHecho(HechoInputDTO hecho, List<MultipartFile> imagenes){

        HechoOutputDTO hechoMapeado = this.hechoMapper(hecho, urlMultimedia);
        return this.dinamicaRepository.guardar(hechoMapeado);
    }


    private List<String> mapearImagenesAUrl(List<MultipartFile> imagenes){
        
        return null;
    }


    private HechoOutputDTO hechoMapper(HechoInputDTO input, List<String> urlsMultimedia) {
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
                .multimedia(urlsMultimedia)
                .build();
    }
}