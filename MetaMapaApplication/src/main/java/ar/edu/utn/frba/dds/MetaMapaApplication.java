package ar.edu.utn.frba.dds;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@ComponentScan(basePackages = {"ar.edu.utn.frba.dds.MetaMapa.exceptions"})
@SpringBootApplication(scanBasePackages = "ar.edu.utn.frba.dds")
public class MetaMapaApplication {
    public static void main(String[] args) {
        SpringApplication.run(MetaMapaApplication.class, args);
    }
}