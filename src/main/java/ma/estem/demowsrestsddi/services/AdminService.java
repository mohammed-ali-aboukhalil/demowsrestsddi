package ma.estem.demowsrestsddi.services;

import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.AdminCreateRequest;
import ma.estem.demowsrestsddi.dto.request.AdminUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.AdminResponse;
import ma.estem.demowsrestsddi.entities.Admin;
import ma.estem.demowsrestsddi.enums.Role;
import ma.estem.demowsrestsddi.exceptions.DuplicateResourceException;
import ma.estem.demowsrestsddi.exceptions.ResourceInUseException;
import ma.estem.demowsrestsddi.exceptions.ResourceNotFoundException;
import ma.estem.demowsrestsddi.repositories.AdminRepository;
import ma.estem.demowsrestsddi.repositories.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<AdminResponse> findAll() {
        return adminRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public AdminResponse findById(Long id) {
        return toResponse(findAdmin(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public AdminResponse create(AdminCreateRequest request) {
        ensureUsernameAvailable(request.username());
        ensureEmailAvailable(request.email(), null);

        Admin admin = new Admin();
        admin.setUsername(request.username());
        admin.setPassword(passwordEncoder.encode(request.password()));
        admin.setNom(request.nom());
        admin.setPrenom(request.prenom());
        admin.setEmail(request.email());
        admin.setRole(Role.ADMIN);
        return toResponse(adminRepository.save(admin));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public AdminResponse update(Long id, AdminUpdateRequest request) {
        Admin admin = findAdmin(id);
        ensureEmailAvailable(request.email(), admin.getIdUser());
        admin.setNom(request.nom());
        admin.setPrenom(request.prenom());
        admin.setEmail(request.email());
        return toResponse(adminRepository.save(admin));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        List<Admin> admins = adminRepository.findAllForUpdate();
        Admin admin = admins.stream()
                .filter(candidate -> candidate.getIdUser().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Administrateur", id));

        if (admins.size() <= 1) {
            throw new ResourceInUseException(
                    "Impossible de supprimer le dernier administrateur du système."
            );
        }
        adminRepository.delete(admin);
    }

    private Admin findAdmin(Long id) {
        return adminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Administrateur", id));
    }

    private void ensureUsernameAvailable(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Ce nom d'utilisateur est déjà utilisé.");
        }
    }

    private void ensureEmailAvailable(String email, Long currentUserId) {
        boolean usedByAnotherUser = userRepository.findByEmail(email)
                .filter(user -> !user.getIdUser().equals(currentUserId))
                .isPresent();
        if (usedByAnotherUser) {
            throw new DuplicateResourceException("Cette adresse email est déjà utilisée.");
        }
    }

    private AdminResponse toResponse(Admin admin) {
        return new AdminResponse(
                admin.getIdAdmin(),
                admin.getUsername(),
                admin.getNom(),
                admin.getPrenom(),
                admin.getEmail(),
                admin.getRole() == null ? null : admin.getRole().name()
        );
    }
}
