package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "ar.edu.utn.frba.dds")
@EnableDiscoveryClient
public class GestionUsuarioApplication {
    public static void main(String[] args) {
        SpringApplication.run(GestionUsuarioApplication.class, args);
    }
}