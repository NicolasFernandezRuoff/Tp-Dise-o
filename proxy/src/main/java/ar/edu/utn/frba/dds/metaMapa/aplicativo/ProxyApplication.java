package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EnableScheduling
@SpringBootApplication
@ComponentScan(basePackages = "ar.edu.utn.frba.dds")
@EntityScan("ar.edu.utn.frba.dds.metaMapa.models")
@EnableJpaRepositories("ar.edu.utn.frba.dds.metaMapa.models.repository")
@EnableDiscoveryClient
public class ProxyApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProxyApplication.class, args);
    }
}