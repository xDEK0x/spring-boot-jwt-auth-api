package com.cursojava.curso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CursoApplication {

	public static void main(String[] args) {
		SpringApplication.run(CursoApplication.class, args);
	}

}
// This is the main class for the Spring Boot application
// It uses @SpringBootApplication to enable auto-configuration, component scanning, and configuration properties
// The main method starts the application by calling SpringApplication.run() with the application class and command-line arguments