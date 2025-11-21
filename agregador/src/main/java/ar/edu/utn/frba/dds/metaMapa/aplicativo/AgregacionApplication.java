package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import io.sentry.Sentry;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = "ar.edu.utn.frba.dds")
@EntityScan("ar.edu.utn.frba.dds.metaMapa.models.entities")
@EnableJpaRepositories(basePackages = "ar.edu.utn.frba.dds.metaMapa.models.repositories")
@EnableDiscoveryClient
public class AgregacionApplication {
    public static void main(String[] args) {
        SpringApplication.run(AgregacionApplication.class, args);
    }
}
