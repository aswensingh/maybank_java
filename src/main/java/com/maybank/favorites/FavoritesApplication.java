package com.maybank.favorites; // This package contains the main application class for the Favorites service.
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// This is the main class for the Favorites application. It uses Spring Boot to run the application.
@SpringBootApplication
public class FavoritesApplication {
    public static void main(String[] args) {
        SpringApplication.run(FavoritesApplication.class, args);
    }
}
