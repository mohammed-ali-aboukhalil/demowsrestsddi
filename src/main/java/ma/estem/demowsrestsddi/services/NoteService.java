package ma.estem.demowsrestsddi.services;

import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.NoteCreateRequest;
import ma.estem.demowsrestsddi.dto.request.NoteUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.NoteResponse;
import ma.estem.demowsrestsddi.entities.Module;
import ma.estem.demowsrestsddi.entities.Note;
import ma.estem.demowsrestsddi.entities.Student;
import ma.estem.demowsrestsddi.exceptions.ResourceNotFoundException;
import ma.estem.demowsrestsddi.repositories.ModuleRepository;
import ma.estem.demowsrestsddi.repositories.NoteRepository;
import ma.estem.demowsrestsddi.repositories.StudentRepository;
import ma.estem.demowsrestsddi.security.CurrentUserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NoteService {

    private final NoteRepository noteRepository;
    private final ModuleRepository moduleRepository;
    private final StudentRepository studentRepository;
    private final CurrentUserService currentUserService;

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<NoteResponse> findAll() {
        return noteRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'PROFESSEUR')")
    @Transactional(readOnly = true)
    public List<NoteResponse> findByStudent(Long idStudent) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (hasRole(authentication, "ADMIN")) {
            return noteRepository.findByStudent_IdUser(idStudent)
                    .stream().map(this::toResponse).toList();
        }

        if (hasRole(authentication, "STUDENT")) {
            Student student = findStudent(idStudent);
            if (!authentication.getName().equals(student.getUsername())) {
                throw new AccessDeniedException(
                        "Un étudiant ne peut consulter que ses propres notes."
                );
            }
            return noteRepository.findByStudent_IdUser(idStudent)
                    .stream().map(this::toResponse).toList();
        }

        if (hasRole(authentication, "PROFESSEUR")) {
            return noteRepository.findByStudentAndProfesseurUsername(
                            idStudent, authentication.getName())
                    .stream().map(this::toResponse).toList();
        }

        throw new AccessDeniedException("Accès refusé.");
    }

    @PreAuthorize("hasRole('PROFESSEUR')")
    @Transactional(readOnly = true)
    public List<NoteResponse> findMyNotes() {
        return noteRepository.findByModuleProfessorAndStudentFiliere(
                        currentUserService.username())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR')")
    public NoteResponse create(NoteCreateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Les données de la note sont obligatoires.");
        }
        validateNoteData(request.valeur(), request.dateExamen());

        Module module = findModule(request.idModule());
        Student student = findStudent(request.idStudent());
        ensureProfessorOwnsModule(module);
        validateStudentModule(student, module);

        Note note = new Note();
        note.setValeur(request.valeur());
        note.setDateExamen(request.dateExamen());
        note.setStudent(student);
        note.setModule(module);

        return toResponse(noteRepository.save(note));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR')")
    public NoteResponse update(Long id, NoteUpdateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Les données de la note sont obligatoires.");
        }
        validateNoteData(request.valeur(), request.dateExamen());

        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note", id));
        Module updatedModule = findModule(request.idModule());
        Student updatedStudent = findStudent(request.idStudent());

        ensureProfessorOwnsModule(note.getModule());
        ensureProfessorOwnsModule(updatedModule);
        validateStudentModule(updatedStudent, updatedModule);

        note.setValeur(request.valeur());
        note.setDateExamen(request.dateExamen());
        note.setStudent(updatedStudent);
        note.setModule(updatedModule);

        return toResponse(noteRepository.save(note));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR')")
    public void delete(Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note", id));
        ensureProfessorOwnsModule(note.getModule());
        noteRepository.delete(note);
    }

    private Module findModule(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant du module est obligatoire.");
        }
        return moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module", id));
    }

    private Student findStudent(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de l'étudiant est obligatoire.");
        }
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", id));
    }

    private void validateStudentModule(Student student, Module module) {
        if (student.getFiliere() == null
                || module.getFiliere() == null
                || !student.getFiliere().getIdFiliere()
                .equals(module.getFiliere().getIdFiliere())) {
            throw new IllegalArgumentException(
                    "L'étudiant doit appartenir à la filière du module."
            );
        }
    }

    private void validateNoteData(Double valeur, LocalDate dateExamen) {
        if (valeur == null || !Double.isFinite(valeur) || valeur < 0 || valeur > 20) {
            throw new IllegalArgumentException("La note doit être comprise entre 0 et 20.");
        }
        if (dateExamen == null) {
            throw new IllegalArgumentException("La date d'examen est obligatoire.");
        }
        if (dateExamen.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La date d'examen ne peut pas être dans le futur.");
        }
    }

    private void ensureProfessorOwnsModule(Module module) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (hasRole(authentication, "PROFESSEUR")
                && (module.getProfesseur() == null
                || !authentication.getName().equals(module.getProfesseur().getUsername()))) {
            throw new AccessDeniedException(
                    "Un professeur ne peut gérer les notes que de ses propres modules."
            );
        }
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }

    private NoteResponse toResponse(Note note) {
        Student student = note.getStudent();
        Module module = note.getModule();
        String nomComplet = student.getPrenom() == null || student.getPrenom().isBlank()
                ? student.getNom()
                : student.getNom() + " " + student.getPrenom();

        return new NoteResponse(
                note.getIdNote(),
                note.getValeur(),
                note.getDateExamen(),
                student.getIdUser(),
                nomComplet,
                module.getIdModule(),
                module.getNomModule()
        );
    }
}
