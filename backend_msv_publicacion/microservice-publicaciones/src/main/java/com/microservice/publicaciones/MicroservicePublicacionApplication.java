package com.microservice.publicaciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class MicroservicePublicacionApplication {

	public static void main(String[] args) {
		SpringApplication.run(MicroservicePublicacionApplication.class, args);
	}

}
