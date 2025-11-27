package ar.edu.utn.frba.dds.metaMapa.models.Fuente;

import ar.edu.utn.frba.dds.metaMapa.models.adapters.apis.Adapter;
import ar.edu.utn.frba.dds.metaMapa.models.adapters.apis.CatedraAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.adapters.apis.MetaMapaAdapter;
import io.sentry.Sentry;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "Fuente_Proxy")
@NoArgsConstructor
@AllArgsConstructor
public class Fuente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "tipo_fuente", nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoFuente tipoFuente;

    @Column
    private String url;
    @Column
    private String apiKey;

    @Transient
    private Adapter adapter;

   // private IPushBaseAdapter pushBaseAdapter;



    public Fuente( TipoFuente tipoFuente, String url, String apiKey
            //, IPushBaseAdapter pushBaseAdapter
                   ) {
        this.tipoFuente = tipoFuente;
        this.url = url;
        this.apiKey = apiKey;
        this.adapter = this.generarAdapter();
        //this.pushBaseAdapter = pushBaseAdapter;
    }

    private Adapter generarAdapter(){
        switch (this.tipoFuente) {
            case CATEDRA -> {
                return new CatedraAdapter(this.url, this.apiKey);
            }
            case METAMAPA -> {
                return new MetaMapaAdapter(this.url, this.apiKey);
            }
            default -> {
                IllegalArgumentException ex = new IllegalArgumentException("TipoFuente no soportado: " + this.tipoFuente);
                Sentry.captureException(ex);
                throw ex;

            }
        }
    }

    public Adapter getAdapter() {
        if (adapter == null) {
            adapter = generarAdapter();
        }
        return adapter;
    }

}
