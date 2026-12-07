
package com.bizpulse.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bizpulse.auth.dto.CurrentUserResponse;
import com.bizpulse.auth.dto.LoginRequest;
import com.bizpulse.auth.dto.LoginResponse;
import com.bizpulse.auth.dto.RegisterRequest;
import com.bizpulse.auth.dto.RegisterResponse;
import com.bizpulse.auth.service.AuthResult;
import com.bizpulse.auth.service.AuthService;
import com.bizpulse.auth.service.RegistrationResult;
import com.bizpulse.auth.service.RegistrationService;
import com.bizpulse.business.dto.UserBusinessResponse;
import com.bizpulse.business.service.UserBusinessService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final AuthService authService;
    private final UserBusinessService userBusinessService;

    public AuthController(
            RegistrationService registrationService,
            AuthService authService,
            UserBusinessService userBusinessService) {
        this.registrationService = registrationService;
        this.authService = authService;
        this.userBusinessService = userBusinessService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        RegistrationResult result = registrationService.register(
                request.name(), request.email(), request.password(), request.businessName());

        return new RegisterResponse(
                result.user().getId(),
                result.user().getName(),
                result.user().getEmail(),
                result.business().getId(),
                result.business().getName(),
                result.membership().getRole().name());
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        AuthResult result = authService.login(request.email(), request.password());

        return new LoginResponse(
                result.accessToken(),
                "Bearer",
                result.expiresIn(),
                result.user().getId(),
                result.user().getName(),
                result.user().getEmail());
    }

    @GetMapping("/me")
    public CurrentUserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return new CurrentUserResponse(
                Long.valueOf(jwt.getSubject()),
                jwt.getClaimAsString("name"),
                jwt.getClaimAsString("email"));
    }

    @GetMapping("/me/businesses")
    public java.util.List<UserBusinessResponse> myBusinesses(
            @AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return userBusinessService.findBusinessesByUserId(userId);
    }
}
