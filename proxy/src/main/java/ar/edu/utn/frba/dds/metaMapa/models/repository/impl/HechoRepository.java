package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IHechoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class HechoRepository implements IHechoRepository {
    private final Map<Integer, List<HechoOutputDTO>> diccionarioDeFuentes = new HashMap<>();
    //           diccionario<ClaveFuente(Solo APIs), List<HechoOutputDTO>>


    @Override
    public Mono<Void> actualizarHechos(Integer idFuente, List<HechoOutputDTO> hechosActuales){
        diccionarioDeFuentes.put(idFuente, hechosActuales);
        return Mono.empty();
    }

    @Override
    public Mono<Void> guardarHechos(Integer idFuente, List<HechoOutputDTO> nuevosHechos) {
        diccionarioDeFuentes.merge(idFuente, nuevosHechos, (hechosViejos, hechosNuevos) -> {
            List<HechoOutputDTO> combinados = new ArrayList<>(hechosViejos);
            combinados.addAll(hechosNuevos);
            return combinados;
        });
        return Mono.empty();
    }

    @Override
    public boolean existeHechoCargado(Integer idFuente, Integer pageSize){
        return diccionarioDeFuentes.containsKey(idFuente) // Si existe la fuente
                 || pageSize == null;
        //          si quiere todas las paginas
    }

    @Override
    public Mono<List<HechoOutputDTO>> obtenerHechosDeUnaPagina(Integer idFuente, Integer pagina, Integer pageSize, LocalDateTime updatedAt) {
        if (!diccionarioDeFuentes.containsKey(idFuente)) return Mono.empty(); // Medio que no hace falta porque ya paso la verificacion del principio pero por las dudas
        List<HechoOutputDTO> hechos = this.filtrarPorFecha(diccionarioDeFuentes.get(idFuente), updatedAt); // Pido los hechos por id de fuente
        if (pageSize == null) {
            return Mono.just(hechos);
        }

        int tamañoRealDiccionario = Math.min(hechos.size(), pageSize); // Por si el pageSize es mas grande que el tamaño del diccionario
        int desde = (pagina - 1) * tamañoRealDiccionario;
        int hasta = Math.min(desde + tamañoRealDiccionario, hechos.size());

        return Mono.just(hechos.subList(desde, hasta));

    }

    private  List<HechoOutputDTO> filtrarPorFecha(List<HechoOutputDTO> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdatedAt().isAfter(updatedAt)).toList();
    }


    @Override
    public Mono<HechoOutputDTO> eliminarPor(Integer idFuente, Integer idHecho) {
        return this.obtenerHechoPor(idFuente, idHecho); // Busco el hecho por una id;
    }

    @Override
    public Mono<HechoOutputDTO> obtenerHechoPor(Integer idFuente, Integer idHecho) {
        HechoOutputDTO hecho = diccionarioDeFuentes.get(idFuente).get(idHecho - 1);
        if (diccionarioDeFuentes.containsKey(idFuente) && hecho != null) {
            return Mono.just(hecho);
        }
        return Mono.empty();
    }




//    @Override
//    public boolean existePaginaDeFuente(Integer idFuente, Integer pagina, Integer pageSize) {
//        return diccionarioDeFuentes.containsKey(idFuente) && // Verifico que existe la idFuente
//                diccionarioDeFuentes.get(idFuente).containsKey(pagina) && // Verifico que existe la pagina
//                diccionarioDeFuentes.get(idFuente).get(pagina).size() >= pageSize; // Verifico que el tamaño de la pagina guadada sea mayor a la solicitada
//    }
//
//    @Override
//    public Mono<List<HechoOutputDTO>> obtenerHechosDeUnaPagina(Integer idFuente, Integer pagina, Integer pageSize) {
//        if (!diccionarioDeFuentes.containsKey(idFuente)) return Mono.empty(); // Medio que no hace falta porque ya paso la verificacion del principio pero por las dudas
//        List<HechoOutputDTO> hechos = diccionarioDeFuentes.get(idFuente).get(pagina); // Pido los hechos por una id y una pagina
//        return Mono.justOrEmpty(hechos.subList(0, pageSize)); // takeo los primeros pageSize ya que esto se contemplo en el primer if
//    }

//    @Override
//    public Mono<Void> guardarHechos(Integer idFuente, Integer pagina, List<HechoOutputDTO> hechos) {
//        Map<Integer, List<HechoOutputDTO>> paginas = diccionarioDeFuentes.computeIfAbsent(idFuente, k -> new HashMap<>());
//      Funcion computeIfAbsent -> Informacion adicional porque es una falopeada
//       * Busca si existe una entrada en diccionarioDeFuentes con la clave idFuente.
//       * Si ya existe, simplemente devuelve su valor (un Map<Integer, List<HechoOutputDTO>>)
//       * Si no existe:
//          # Ejecuta k -> new HashMap<>() (una función lambda que ignora k y crea un nuevo HashMap vacío que despues se le cargaran los datos).
//          # Inserta esa clave con ese nuevo mapa como valor.
//
//      Devolviendo una Pagina nueva
//        paginas.put(pagina, hechos); // -> Modifica el subdiccionario guardado
//        return Mono.empty(); // Retorna que se pudo guardar correctamente pero Asincronamente
//    }
//
//
//    @Override
//    public Mono<HechoOutputDTO> eliminarPor(Integer idFuente, Integer idHecho) {
//        HechoOutputDTO hecho = this.obtenerHechoPor(idFuente, idHecho); // Busco el hecho por una id
//        if (hecho == null) {
//            return Mono.empty(); // Siempre se devuelve mono ya que es lo qeu eniende el metodo qeu lo llama
//        }
//
//        hecho.setEliminado(true); // seteo el eliminado
//        hecho.setUpdatedAt(LocalDate.now().atStartOfDay()); // cambio la fecha de actualizacion
//        return Mono.just(hecho);
//    }
//
//
//
//    private HechoOutputDTO obtenerHechoPor(Integer idFuente, Integer idHecho) {
//        Map<Integer, List<HechoOutputDTO>> paginas = diccionarioDeFuentes.get(idFuente); // Consigo todas las paginas
//        if (paginas == null) return null;
//
//        for (List<HechoOutputDTO> hechos : paginas.values()) { // Itero por pagina
//            for (HechoOutputDTO hecho : hechos) { // Iterpo por la lista de hechos
//                if (hecho.getIdHehco().equals(idHecho)) { // hasta conseguir el hecho qeu coincida el id
//                    return hecho; // retorno el objeto modificado
//                }
//            }
//        }
//        return null;
//    }

}
