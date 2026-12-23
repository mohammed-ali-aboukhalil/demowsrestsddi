package ma.estem.demowsrestsddi.services;

import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.ModuleCreateRequest;
import ma.estem.demowsrestsddi.dto.request.ModuleUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.ModuleResponse;
import ma.estem.demowsrestsddi.entities.Filiere;
import ma.estem.demowsrestsddi.entities.Module;
import ma.estem.demowsrestsddi.entities.Professeur;
import ma.estem.demowsrestsddi.exceptions.ResourceInUseException;
import ma.estem.demowsrestsddi.exceptions.ResourceNotFoundException;
import ma.estem.demowsrestsddi.repositories.FiliereRepository;
import ma.estem.demowsrestsddi.repositories.ModuleRepository;
import ma.estem.demowsrestsddi.repositories.NoteRepository;
import ma.estem.demowsrestsddi.repositories.ProfesseurRepository;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR', 'STUDENT')")
    @Transactional(readOnly = true)
    public List<ModuleResponse> findAll() {
        return moduleRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR', 'STUDENT')")
    @Transactional(readOnly = true)
    public List<ModuleResponse> findByFiliere(Long idFiliere) {
        findFiliere(idFiliere);
        return moduleRepository.findByFiliereIdFiliere(idFiliere)
                .stream()
                .map(this::toResponse)
                .toList();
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
