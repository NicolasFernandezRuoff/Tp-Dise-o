package ar.edu.utn.frba.dds.metaMapa.config;

import graphql.scalars.ExtendedScalars;
import graphql.schema.idl.RuntimeWiring;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GraphQlConfig {

    @Bean
    public RuntimeWiring.Builder runtimeWiringBuilder() {
        return RuntimeWiring.newRuntimeWiring()
                .scalar(ExtendedScalars.DateTime);
    }
}
