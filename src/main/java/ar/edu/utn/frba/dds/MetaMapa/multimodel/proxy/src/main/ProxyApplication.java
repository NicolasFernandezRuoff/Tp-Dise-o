package main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProxyApplication {

    public static void main(String[] args) {
        System.out.println("HOLAA");
        SpringApplication.run(ProxyApplication.class, args);
    }
}