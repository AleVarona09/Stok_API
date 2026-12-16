package com.stock_api.stok_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class StokApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(StokApiApplication.class, args);
    }

}
