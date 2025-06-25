package ar.edu.utn.frba.dds.metaMapa.adapters;

import ar.edu.utn.frba.dds.metaMapa.Mapper;
import ar.edu.utn.frba.dds.metaMapa.dtos.externos.APIResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.List;


@Data
@Component
public class APIAdapter implements IAPIAdapter {
    @Override
    public List<Hecho> adapterGetHechosAPI(APIResponse response, Long idFuente) {
        return response.getData().stream()
            .map(data -> Mapper.hechoAPItoHecho(data, idFuente))
            .toList();
    }
}
