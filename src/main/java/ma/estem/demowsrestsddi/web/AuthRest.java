package ma.estem.demowsrestsddi.web;

import lombok.AllArgsConstructor;
import ma.estem.demowsrestsddi.entities.Admin;
import ma.estem.demowsrestsddi.repositories.AdminRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin("*") // Autorise l'application mobile Flutter à appeler l'API
@AllArgsConstructor
public class AuthRest {

    private AdminRepository adminRepository;

    // POST http://localhost:8095/auth/login
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        Admin admin = adminRepository.findByUsernameAndPassword(username, password);
        Map<String, Object> response = new LinkedHashMap<>();

        // Vérifie que l'utilisateur existe ET que son rôle est ADMIN
        if (admin != null && "ADMIN".equalsIgnoreCase(admin.getRole())) {
            response.put("success", true);
            response.put("message", "Connexion administrateur réussie");
            response.put("idAdmin", admin.getIdAdmin());
            response.put("username", admin.getUsername());
            response.put("nomComplet", admin.getNomComplet());
            response.put("role", admin.getRole());
            return ResponseEntity.ok(response);
        }

        // Refus d'accès (401 Unauthorized) si identifiants faux ou rôle non-ADMIN
        response.put("success", false);
        response.put("message", "Accès refusé : identifiants incorrects ou rôle non administrateur.");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
}