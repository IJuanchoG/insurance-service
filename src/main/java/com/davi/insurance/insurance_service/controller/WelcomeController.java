package com.davi.insurance.insurance_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Root endpoint returning a welcome message for the Insurance Service API.
 */
@RestController
@Tag(name = "Welcome", description = "Bienvenida a la API")
public class WelcomeController {

    @GetMapping("/")
    @Operation(summary = "Mensaje de bienvenida")
    public ResponseEntity<String> welcome() {
        return ResponseEntity.ok("Bienvenido a la Aseguradora");
    }
}
