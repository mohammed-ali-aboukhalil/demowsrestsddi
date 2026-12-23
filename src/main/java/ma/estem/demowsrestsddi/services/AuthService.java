package ma.estem.demowsrestsddi.services;

import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.entities.User;
import ma.estem.demowsrestsddi.repositories.UserRepository;
import ma.estem.demowsrestsddi.security.JwtService;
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
