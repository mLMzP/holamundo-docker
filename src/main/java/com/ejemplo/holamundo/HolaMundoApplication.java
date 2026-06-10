package com.ejemplo.holamundo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Toda la aplicacion en una clase.
 *
 * Lo unico que hay que saber de Spring Boot para esta demo:
 *  - @RestController + @GetMapping("/") -> cuando alguien visita la raiz,
 *    se ejecuta el metodo hola() y devuelve JSON.
 *  - @Value("${app.saludo}") -> inyecta el valor de la propiedad "app.saludo",
 *    que cambia segun el perfil activo (dev o prod).
 */
@SpringBootApplication
@RestController
public class HolaMundoApplication {

    @Value("${app.saludo}")
    private String saludo;

    @Value("${spring.profiles.active:ninguno}")
    private String perfil;

    public static void main(String[] args) {
        SpringApplication.run(HolaMundoApplication.class, args);
    }

    @GetMapping("/")
    public Map<String, String> hola() {
        return Map.of(
                "mensaje", saludo,
                "entorno", perfil
        );
    }
}
