package ar.edu.utn.frba.dds.metamapa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

//@ComponentScan(basePackages = {"ar.edu.utn.frba.dds.metamapa.exceptions"})
@SpringBootApplication
@ComponentScan(basePackages = {
        "ar.edu.utn.frba.dds.metamapa.exceptions",
        "ar.edu.utn.frba.dds.metamapa"
})
public class MetaMapaApplication {
    public static void main(String[] args) {
        SpringApplication.run(MetaMapaApplication.class, args);
    }
}