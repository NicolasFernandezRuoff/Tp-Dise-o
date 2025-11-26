package ar.edu.utn.frba.dds.metaMapa.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GraphQlRequestBody {
    private String query;
    private Object variables;
}