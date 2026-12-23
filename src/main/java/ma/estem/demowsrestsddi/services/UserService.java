package ma.estem.demowsrestsddi.services;

import lombok.AllArgsConstructor;
import ma.estem.demowsrestsddi.entities.User;
import ma.estem.demowsrestsddi.exceptions.ResourceNotFoundException;
import ma.estem.demowsrestsddi.repositories.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.regex.Pattern;

@Service
@AllArgsConstructor
public class UserService {

    private static final Pattern BCRYPT_HASH =
            Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PreAuthorize("hasRole('ADMIN')")
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public User create(User user) {
        user.setPassword(encodeIfNeeded(user.getPassword()));
        return userRepository.save(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public User update(Long id, User details) {
        User user = findById(id);
        user.setUsername(details.getUsername());
        if (details.getPassword() != null && !details.getPassword().isBlank()) {
            user.setPassword(encodeIfNeeded(details.getPassword()));
        }
        user.setNom(details.getNom());
        user.setPrenom(details.getPrenom());
        user.setEmail(details.getEmail());
        user.setRole(details.getRole());
        return userRepository.save(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        userRepository.delete(findById(id));
    }

    private String encodeIfNeeded(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire");
        }
        return BCRYPT_HASH.matcher(password).matches() ? password : passwordEncoder.encode(password);
    }
}
