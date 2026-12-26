package ma.estem.demowsrestsddi.services;

import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.ModuleCreateRequest;
import ma.estem.demowsrestsddi.dto.request.ModuleUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.ModuleResponse;
import ma.estem.demowsrestsddi.entities.Filiere;
import ma.estem.demowsrestsddi.entities.Module;
import ma.estem.demowsrestsddi.entities.Professeur;
import ma.estem.demowsrestsddi.entities.Student;
import ma.estem.demowsrestsddi.exceptions.ResourceInUseException;
import ma.estem.demowsrestsddi.exceptions.ResourceNotFoundException;
import ma.estem.demowsrestsddi.repositories.FiliereRepository;
import ma.estem.demowsrestsddi.repositories.ModuleRepository;
import ma.estem.demowsrestsddi.repositories.NoteRepository;
import ma.estem.demowsrestsddi.repositories.ProfesseurRepository;
import ma.estem.demowsrestsddi.repositories.StudentRepository;
import ma.estem.demowsrestsddi.security.CurrentUserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final FiliereRepository filiereRepository;
    private final ProfesseurRepository professeurRepository;
    private final NoteRepository noteRepository;
    private final StudentRepository studentRepository;
    private final CurrentUserService currentUserService;

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR', 'STUDENT')")
    @Transactional(readOnly = true)
    public List<ModuleResponse> findAll() {
        List<Module> modules;
        if (hasRole("ADMIN")) {
            modules = moduleRepository.findAll();
        } else if (hasRole("PROFESSEUR")) {
            modules = moduleRepository.findByProfesseur_Username(
                    currentUserService.username());
        } else if (hasRole("STUDENT")) {
            modules = moduleRepository.findByFiliereIdFiliere(
                    currentStudentFiliereId());
        } else {
            throw new AccessDeniedException("Accès refusé.");
        }
        return modules
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR', 'STUDENT')")
    @Transactional(readOnly = true)
    public List<ModuleResponse> findByFiliere(Long idFiliere) {
        findFiliere(idFiliere);
        List<Module> modules;
        if (hasRole("ADMIN")) {
            modules = moduleRepository.findByFiliereIdFiliere(idFiliere);
        } else if (hasRole("PROFESSEUR")) {
            modules = moduleRepository.findByFiliere_IdFiliereAndProfesseur_Username(
                    idFiliere, currentUserService.username());
        } else if (hasRole("STUDENT")) {
            if (!currentStudentFiliereId().equals(idFiliere)) {
                throw new AccessDeniedException(
                        "Un étudiant ne peut consulter que les modules de sa filière."
                );
            }
            modules = moduleRepository.findByFiliereIdFiliere(idFiliere);
        } else {
            throw new AccessDeniedException("Accès refusé.");
        }
        return modules
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasRole('PROFESSEUR')")
    @Transactional(readOnly = true)
    public List<ModuleResponse> findMyModulesAsProfessor() {
        return moduleRepository.findByProfesseur_Username(currentUserService.username())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasRole('STUDENT')")
    @Transactional(readOnly = true)
    public List<ModuleResponse> findMyModulesAsStudent() {
        return moduleRepository.findByFiliereIdFiliere(currentStudentFiliereId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Long currentStudentFiliereId() {
        Filiere filiere = studentRepository.findByUsername(currentUserService.username())
                .map(Student::getFiliere)
                .orElseThrow(() -> new AccessDeniedException(
                        "Le compte authentifié ne correspond pas à un étudiant."
                ));
        if (filiere == null) {
            throw new AccessDeniedException(
                    "L'étudiant authentifié n'est associé à aucune filière."
            );
        }
        return filiere.getIdFiliere();
    }

    private boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ModuleResponse create(ModuleCreateRequest request) {
        validateCoefficient(request.coefficient());
        Filiere filiere = findFiliere(request.idFiliere());
        Professeur professeur = findProfesseur(request.idProfesseur());

        Module module = new Module();
        module.setNomModule(request.nomModule());
        module.setCoefficient(request.coefficient());
        module.setFiliere(filiere);
        module.setProfesseur(professeur);
        return toResponse(moduleRepository.save(module));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ModuleResponse update(Long id, ModuleUpdateRequest request) {
        validateCoefficient(request.coefficient());
        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module", id));
        Filiere filiere = findFiliere(request.idFiliere());
        Professeur professeur = findProfesseur(request.idProfesseur());

        module.setNomModule(request.nomModule());
        module.setCoefficient(request.coefficient());
        module.setFiliere(filiere);
        module.setProfesseur(professeur);
        return toResponse(moduleRepository.save(module));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module", id));
        if (noteRepository.existsByModule_IdModule(id)) {
            throw new ResourceInUseException(
                    "Impossible de supprimer ce module : des notes lui sont associées."
            );
        }
        moduleRepository.delete(module);
    }

    private Filiere findFiliere(Long id) {
        return filiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filière", id));
    }

    private Professeur findProfesseur(Long id) {
        return professeurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Professeur", id));
    }

    private void validateCoefficient(Double coefficient) {
        if (coefficient == null || !Double.isFinite(coefficient) || coefficient <= 0) {
            throw new IllegalArgumentException("Le coefficient doit être positif.");
        }
    }

    private ModuleResponse toResponse(Module module) {
        Filiere filiere = module.getFiliere();
        Professeur professeur = module.getProfesseur();
        return new ModuleResponse(
                module.getIdModule(),
                module.getNomModule(),
                module.getCoefficient(),
                filiere == null ? null : filiere.getIdFiliere(),
                filiere == null ? null : filiere.getNomFiliere(),
                professeur == null ? null : professeur.getIdProfesseur(),
                professeur == null ? null : professeur.getNomProfesseur()
        );
    }
}
