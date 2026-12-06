package com.bizpulse.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bizpulse.auth.dto.RegisterRequest;
import com.bizpulse.auth.dto.RegisterResponse;
import com.bizpulse.auth.service.RegistrationResult;
import com.bizpulse.auth.service.RegistrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegistrationService registrationService;

    public AuthController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    /**
     * Registra un usuario y crea su primera empresa.
     *
     * @Valid activa las validaciones declaradas en RegisterRequest
     *        antes de ejecutar la lógica del servicio.
     *
     *        HTTP 201 indica que el recurso se ha creado correctamente.
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(
            @Valid @RequestBody RegisterRequest request) {

        // El controlador delega toda la lógica de negocio al servicio.
        RegistrationResult result = registrationService.register(
                request.name(),
                request.email(),
                request.password(),
                request.businessName());

        // Construimos una respuesta controlada, sin exponer las entidades JPA.
        return new RegisterResponse(
                result.user().getId(),
                result.user().getName(),
                result.user().getEmail(),
                result.business().getId(),
                result.business().getName(),
                result.membership().getRole().name());
    }
}