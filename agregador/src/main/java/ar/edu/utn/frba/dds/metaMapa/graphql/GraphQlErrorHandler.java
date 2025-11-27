package ar.edu.utn.frba.dds.metaMapa.graphql;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;
import reactor.core.publisher.Mono;
/*
@ControllerAdvice
public class GraphQLErrorHandler implements GraphQlExceptionHandler {

    @Override
    public Mono<GraphQLError> handleException(Throwable ex) {
        return Mono.just(GraphqlErrorBuilder.newError().message(ex.getMessage()).build());
    }
}
ToDo
 */