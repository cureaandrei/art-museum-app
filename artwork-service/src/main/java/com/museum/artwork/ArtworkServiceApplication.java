package com.museum.artwork;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ArtworkServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ArtworkServiceApplication.class, args);
    }
}
