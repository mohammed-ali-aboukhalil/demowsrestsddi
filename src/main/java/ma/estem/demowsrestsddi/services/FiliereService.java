package ma.estem.demowsrestsddi.services;

import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.response.ClassementResponse;
import ma.estem.demowsrestsddi.dto.response.StudentRankResponse;
import ma.estem.demowsrestsddi.dto.request.FiliereCreateRequest;
import ma.estem.demowsrestsddi.dto.request.FiliereUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.FiliereResponse;
import ma.estem.demowsrestsddi.entities.Filiere;
import ma.estem.demowsrestsddi.entities.Student;
import ma.estem.demowsrestsddi.exceptions.DuplicateResourceException;
import ma.estem.demowsrestsddi.exceptions.ResourceInUseException;
import ma.estem.demowsrestsddi.exceptions.ResourceNotFoundException;
import ma.estem.demowsrestsddi.repositories.FiliereRepository;
import ma.estem.demowsrestsddi.repositories.ModuleRepository;
import ma.estem.demowsrestsddi.repositories.StudentRepository;
import ma.estem.demowsrestsddi.security.CurrentUserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class FiliereService {

    private final FiliereRepository filiereRepository;
    private final StudentRepository studentRepository;
    private final ModuleRepository moduleRepository;
    private final CurrentUserService currentUserService;

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR', 'STUDENT')")
    @Transactional(readOnly = true)
    public List<FiliereResponse> findAll() {
        return filiereRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR', 'STUDENT')")
    @Transactional(readOnly = true)
    public FiliereResponse findById(Long id) {
        return toResponse(findFiliereEntity(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public FiliereResponse create(FiliereCreateRequest request) {
        String code = normalizeCode(request.codeFiliere());
        ensureCodeAvailable(code, null);
        Filiere filiere = new Filiere();
        filiere.setCodeFiliere(code);
        filiere.setNomFiliere(request.nomFiliere());
        return toResponse(filiereRepository.save(filiere));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public FiliereResponse update(Long id, FiliereUpdateRequest request) {
        Filiere filiere = findFiliereEntity(id);
        String code = normalizeCode(request.codeFiliere());
        ensureCodeAvailable(code, id);
        filiere.setCodeFiliere(code);
        filiere.setNomFiliere(request.nomFiliere());
        return toResponse(filiereRepository.save(filiere));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Filiere filiere = findFiliereEntity(id);
        if (studentRepository.existsByFiliere_IdFiliere(id)
                || moduleRepository.existsByFiliere_IdFiliere(id)) {
            throw new ResourceInUseException(
                    "Impossible de supprimer cette filière : elle contient encore des étudiants ou des modules."
            );
        }
        filiereRepository.delete(filiere);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR')")
    @Transactional(readOnly = true)
    public List<ClassementResponse> getClassement(Long id) {
        findFiliereEntity(id);
        ensureCanViewRanking(id);
        return buildRanking(id);
    }

    @PreAuthorize("hasRole('STUDENT')")
    @Transactional(readOnly = true)
    public StudentRankResponse getMyRanking() {
        Student student = studentRepository.findByUsername(currentUserService.username())
                .orElseThrow(() -> new AccessDeniedException(
                        "Le compte authentifié ne correspond pas à un étudiant."
                ));
        if (student.getFiliere() == null) {
            throw new AccessDeniedException(
                    "L'étudiant authentifié n'est associé à aucune filière."
            );
        }
        List<ClassementResponse> ranking =
                buildRanking(student.getFiliere().getIdFiliere());
        return ranking.stream()
                .filter(row -> row.idStudent().equals(student.getIdStudent()))
                .findFirst()
                .map(row -> new StudentRankResponse(
                        row.idStudent(), row.moyenne(), row.rang()
                ))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Classement de l'étudiant", student.getIdStudent()
                ));
    }

    private List<ClassementResponse> buildRanking(Long id) {
        List<RankingCandidate> classement = studentRepository.findRankingByFiliereId(id).stream()
                .map(row -> new RankingCandidate(
                        row.getStudentId(),
                        row.getFirstName() + " " + row.getLastName(),
                        round(row.getWeightedAverage() == null ? 0.0 : row.getWeightedAverage())
                ))
                .sorted(Comparator.comparingDouble(RankingCandidate::moyenne).reversed()
                        .thenComparing(RankingCandidate::nomComplet))
                .toList();

        List<ClassementResponse> classementAvecRang = new ArrayList<>();
        double moyennePrecedente = Double.NaN;
        int rang = 0;
        for (int i = 0; i < classement.size(); i++) {
            RankingCandidate ligne = classement.get(i);
            if (i == 0 || Double.compare(ligne.moyenne(), moyennePrecedente) != 0) {
                rang = i + 1;
                moyennePrecedente = ligne.moyenne();
            }
            classementAvecRang.add(new ClassementResponse(
                    ligne.idStudent(),
                    ligne.nomComplet(),
                    ligne.moyenne(),
                    rang
            ));
        }
        return classementAvecRang;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private void ensureCanViewRanking(Long idFiliere) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new AccessDeniedException("Authentification requise.");
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            return;
        }

        boolean isProfessor = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_PROFESSEUR"));
        if (isProfessor && moduleRepository
                .existsByFiliere_IdFiliereAndProfesseur_Username(idFiliere, authentication.getName())) {
            return;
        }

        throw new AccessDeniedException(
                "Vous ne pouvez consulter le classement que des filières autorisées."
        );
    }

    private Filiere findFiliereEntity(Long id) {
        return filiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filière", id));
    }

    private void ensureCodeAvailable(String code, Long currentId) {
        filiereRepository.findByCodeFiliere(code)
                .filter(existing -> !existing.getIdFiliere().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Une filière avec le code " + code + " existe déjà."
                    );
                });
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private FiliereResponse toResponse(Filiere filiere) {
        return new FiliereResponse(
                filiere.getIdFiliere(),
                filiere.getCodeFiliere(),
                filiere.getNomFiliere()
        );
    }

    private record RankingCandidate(Long idStudent, String nomComplet, double moyenne) {
    }
}
