package ar.edu.utn.frba.dds.metaMapa.models.entities.spam;

import ar.edu.utn.frba.dds.metaMapa.models.entities.spam.interfaz.ISpamDetector;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static ar.edu.utn.frba.dds.metaMapa.models.entities.spam.CorpusLoader.leerCorpus;

@Component
public class SpamDetectorTFIDF implements ISpamDetector {

    private final VectorizadorTFIDF validador;

    public SpamDetectorTFIDF() throws IOException {
        this.validador = new VectorizadorTFIDF(leerCorpus("corpus.txt"));
    }

    @Override
    public boolean esSpam(String motivo) {
        return !validador.esFundamentoValido(motivo);
    }
}

