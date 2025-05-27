package ar.edu.utn.frba.dds.metaMapa.models.spam;

import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISpamDetector;
import java.util.*;

public class SpamDetectorTFIDF implements ISpamDetector {

    private final VectorizadorTFIDF validador;

    public SpamDetectorTFIDF(List<String> corpus) {
        this.validador = new VectorizadorTFIDF(corpus);
    }

    @Override
    public boolean esSpam(String motivo) {
        return !validador.esFundamentoValido(motivo);
    }

}

