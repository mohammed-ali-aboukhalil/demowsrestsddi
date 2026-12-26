package ma.estem.demowsrestsddi.services;

import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.response.AdminResponse;
import ma.estem.demowsrestsddi.dto.response.ProfesseurResponse;
import ma.estem.demowsrestsddi.dto.response.StudentFiliereResponse;
import ma.estem.demowsrestsddi.dto.response.StudentProfileResponse;
import ma.estem.demowsrestsddi.entities.Admin;
import ma.estem.demowsrestsddi.entities.Professeur;
import ma.estem.demowsrestsddi.entities.Student;
import ma.estem.demowsrestsddi.entities.User;
import ma.estem.demowsrestsddi.repositories.UserRepository;
import ma.estem.demowsrestsddi.security.CurrentUserService;
import ma.estem.demowsrestsddi.security.JwtService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private static final Pattern BCRYPT_HASH =
            Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    public Optional<AuthenticationResult> authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return Optional.empty();
        }

        return userRepository.findByUsername(username)
                .filter(user -> authenticatePassword(user, password))
                .map(user -> new AuthenticationResult(
                        user.getIdUser(),
                        user.getUsername(),
                        fullName(user),
                        user.getRole().name(),
                        jwtService.generateToken(user)
                ));
    }

    @PreAuthorize("isAuthenticated()")
    @Transactional(readOnly = true)
    public Object getCurrentProfile() {
        String username = currentUserService.username();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AccessDeniedException(
                        "Le compte authentifié est introuvable."
                ));

        if (user instanceof Admin admin) {
            return new AdminResponse(
                    admin.getIdAdmin(), admin.getUsername(), admin.getNom(),
                    admin.getPrenom(), admin.getEmail(), admin.getRole().name()
            );
        }
        if (user instanceof Professeur professeur) {
            return new ProfesseurResponse(
                    professeur.getIdProfesseur(), professeur.getUsername(),
                    professeur.getNom(), professeur.getPrenom(), professeur.getEmail(),
                    professeur.getSpecialite(), professeur.getRole().name()
            );
        }
        if (user instanceof Student student) {
            return new StudentProfileResponse(
                    student.getIdStudent(), student.getUsername(),
                    student.getFirstNameStudent(), student.getLastNameStudent(),
                    student.getEmailStudent(),
                    student.getFiliere() == null ? null : new StudentFiliereResponse(
                            student.getFiliere().getIdFiliere(),
                            student.getFiliere().getCodeFiliere(),
                            student.getFiliere().getNomFiliere()
                    ),
                    student.getRole().name()
            );
        }
        throw new IllegalStateException("Le type de profil authentifié n'est pas pris en charge.");
    }

    private boolean authenticatePassword(User user, String password) {
        String storedPassword = user.getPassword();
        if (BCRYPT_HASH.matcher(storedPassword).matches()) {
            return passwordEncoder.matches(password, storedPassword);
        }

        if (password.equals(storedPassword)) {
            user.setPassword(passwordEncoder.encode(password));
            userRepository.save(user);
            return true;
        }

        return false;
    }

    private String fullName(User user) {
        return user.getPrenom() == null || user.getPrenom().isBlank()
                ? user.getNom()
                : user.getNom() + " " + user.getPrenom();
    }

    public record AuthenticationResult(
            Long userId,
            String username,
            String nomComplet,
            String role,
            String token
    ) {
    }
}
