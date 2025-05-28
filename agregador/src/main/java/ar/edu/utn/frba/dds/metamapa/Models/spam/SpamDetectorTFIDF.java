package ar.edu.utn.frba.dds.metaMapa.models.spam;

import ar.edu.utn.frba.dds.metaMapa.models.spam.interfaz.ISpamDetector;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static ar.edu.utn.frba.dds.metaMapa.models.spam.CorpusLoader.cargarCorpusDesdeArchivo;

@Component
public class SpamDetectorTFIDF implements ISpamDetector {

    private final VectorizadorTFIDF validador;

    public SpamDetectorTFIDF() throws IOException {
        this.validador = new VectorizadorTFIDF(cargarCorpusDesdeArchivo("corpus.txt"));
    }

    @Override
    public boolean esSpam(String motivo) {
        return !validador.esFundamentoValido(motivo);
    }


}

