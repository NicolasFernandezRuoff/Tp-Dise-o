package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class AuthSSOApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthSSOApplication.class, args);
    }
}