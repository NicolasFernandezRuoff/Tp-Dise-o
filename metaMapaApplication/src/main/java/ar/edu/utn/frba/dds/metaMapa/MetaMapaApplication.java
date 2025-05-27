package ar.edu.utn.frba.dds.metaMapa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;


//@EnableScheduling
//@SpringBootApplication(scanBasePackages = "ar.edu.utn.frba.dds.metaMapa")
//@ComponentScan(basePackages = {"ar.edu.utn.frba.dds.metaMapa.exceptions"})
@EnableScheduling
@SpringBootApplication
@ComponentScan(basePackages = {
        "ar.edu.utn.frba.dds.metaMapa.exceptions",
        "ar.edu.utn.frba.dds.metaMapa"
})
public class MetaMapaApplication {
    public static void main(String[] args) {
        SpringApplication.run(MetaMapaApplication.class, args);
    }
}
