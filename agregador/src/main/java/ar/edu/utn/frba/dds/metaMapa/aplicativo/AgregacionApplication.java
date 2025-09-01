package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = "ar.edu.utn.frba.dds")
public class AgregacionApplication {
    public static void main(String[] args) {
        SpringApplication.run(AgregacionApplication.class, args);
    }
}
