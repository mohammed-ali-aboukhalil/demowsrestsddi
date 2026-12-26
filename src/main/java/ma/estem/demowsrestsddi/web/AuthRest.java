package ma.estem.demowsrestsddi.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.LoginRequest;
import ma.estem.demowsrestsddi.dto.response.LoginResponse;
import ma.estem.demowsrestsddi.services.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthRest {

    private final AuthService authService;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getCurrentProfile() {
        return ResponseEntity.ok(authService.getCurrentProfile());
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest credentials) {
        return authService.authenticate(credentials.username(), credentials.password())
                .map(result -> ResponseEntity.ok(new LoginResponse(
                        true,
                        "Connexion réussie",
                        result.userId(),
                        result.username(),
                        result.nomComplet(),
                        result.role(),
                        result.token(),
                        "Bearer",
                        expirationMs / 1000
                )))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new LoginResponse(
                                false,
                                "Identifiants incorrects.",
                                null, null, null, null, null, null, null
                        )));
    }
}
