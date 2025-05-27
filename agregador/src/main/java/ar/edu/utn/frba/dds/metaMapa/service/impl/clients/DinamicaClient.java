package ar.edu.utn.frba.dds.metaMapa.service.impl.clients;

import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
public class DinamicaClient extends AbstractClient {
    public DinamicaClient(IAgregacionRepository agregacionRepository,
                           @Value("${dinamica.api.base-url}") String baseUrl) {
        super(agregacionRepository, baseUrl);
        setPATH_API("/api/dinamicas");
    }
}