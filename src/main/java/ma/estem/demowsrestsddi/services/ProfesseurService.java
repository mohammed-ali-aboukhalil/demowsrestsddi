package ma.estem.demowsrestsddi.services;

import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.ProfesseurCreateRequest;
import ma.estem.demowsrestsddi.dto.request.ProfesseurUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.ProfesseurResponse;
import ma.estem.demowsrestsddi.dto.response.StudentDirectoryResponse;
import ma.estem.demowsrestsddi.dto.response.StudentFiliereResponse;
import ma.estem.demowsrestsddi.entities.Professeur;
import ma.estem.demowsrestsddi.enums.Role;
import ma.estem.demowsrestsddi.exceptions.DuplicateResourceException;
import ma.estem.demowsrestsddi.exceptions.ResourceInUseException;
import ma.estem.demowsrestsddi.exceptions.ResourceNotFoundException;
import ma.estem.demowsrestsddi.repositories.ModuleRepository;
import ma.estem.demowsrestsddi.repositories.ProfesseurRepository;
import ma.estem.demowsrestsddi.repositories.StudentRepository;
import ma.estem.demowsrestsddi.repositories.UserRepository;
import ma.estem.demowsrestsddi.security.CurrentUserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProfesseurService {

    private final ProfesseurRepository professeurRepository;
    private final ModuleRepository moduleRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<ProfesseurResponse> findAll() {
        return professeurRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR')")
    @Transactional(readOnly = true)
    public ProfesseurResponse findById(Long id) {
        Professeur professeur = findProfesseur(id);
        ensureSelfOrAdmin(professeur);
        return toResponse(professeur);
    }

    @PreAuthorize("hasRole('PROFESSEUR')")
    @Transactional(readOnly = true)
    public List<StudentDirectoryResponse> findMyStudents() {
        return studentRepository.findByProfessorUsername(currentUserService.username())
                .stream()
                .map(student -> {
                    if (student.getFiliere() == null) {
                        throw new IllegalStateException(
                                "Un étudiant affecté au professeur n'a pas de filière."
                        );
                    }
                    return new StudentDirectoryResponse(
                            student.getIdStudent(),
                            student.getFirstNameStudent(),
                            student.getLastNameStudent(),
                            new StudentFiliereResponse(
                                    student.getFiliere().getIdFiliere(),
                                    student.getFiliere().getCodeFiliere(),
                                    student.getFiliere().getNomFiliere()
                            )
                    );
                })
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ProfesseurResponse create(ProfesseurCreateRequest request) {
        ensureUsernameAvailable(request.username());
        ensureEmailAvailable(request.email(), null);
        Professeur professeur = new Professeur();
        professeur.setUsername(request.username());
        professeur.setPassword(passwordEncoder.encode(request.password()));
        professeur.setNom(request.nom());
        professeur.setPrenom(request.prenom());
        professeur.setEmail(request.email());
        professeur.setSpecialite(request.specialite());
        professeur.setRole(Role.PROFESSEUR);

        return toResponse(professeurRepository.save(professeur));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ProfesseurResponse update(Long id, ProfesseurUpdateRequest request) {
        Professeur professeur = findProfesseur(id);
        ensureEmailAvailable(request.email(), professeur.getIdUser());
        professeur.setNom(request.nom());
        professeur.setPrenom(request.prenom());
        professeur.setEmail(request.email());
        professeur.setSpecialite(request.specialite());

        return toResponse(professeurRepository.save(professeur));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Professeur professeur = findProfesseur(id);
        if (moduleRepository.existsByProfesseur_IdUser(id)) {
            throw new ResourceInUseException(
                    "Impossible de supprimer ce professeur : il est affecté à un ou plusieurs modules."
            );
        }
        professeurRepository.delete(professeur);
    }

    private Professeur findProfesseur(Long id) {
        return professeurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Professeur", id));
    }

    private void ensureSelfOrAdmin(Professeur professeur) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new AccessDeniedException("Authentification requise.");
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        boolean isOwner = authentication.getName().equals(professeur.getUsername());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Vous ne pouvez consulter que votre propre profil.");
        }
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

    private ProfesseurResponse toResponse(Professeur professeur) {
        return new ProfesseurResponse(
                professeur.getIdProfesseur(),
                professeur.getUsername(),
                professeur.getNom(),
                professeur.getPrenom(),
                professeur.getEmail(),
                professeur.getSpecialite(),
                professeur.getRole() == null ? null : professeur.getRole().name()
        );
    }
}
