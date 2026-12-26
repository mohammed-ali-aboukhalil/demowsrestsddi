package ma.estem.demowsrestsddi.services;

import lombok.AllArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.StudentCreateRequest;
import ma.estem.demowsrestsddi.dto.request.StudentUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.StudentAverageResponse;
import ma.estem.demowsrestsddi.dto.response.StudentFiliereResponse;
import ma.estem.demowsrestsddi.dto.response.StudentResponse;
import ma.estem.demowsrestsddi.dto.response.StudentDirectoryResponse;
import ma.estem.demowsrestsddi.dto.response.StudentStatsResponse;
import ma.estem.demowsrestsddi.dto.response.NoteResponse;
import ma.estem.demowsrestsddi.entities.Filiere;
import ma.estem.demowsrestsddi.entities.Note;
import ma.estem.demowsrestsddi.entities.Student;
import ma.estem.demowsrestsddi.enums.Role;
import ma.estem.demowsrestsddi.exceptions.DuplicateResourceException;
import ma.estem.demowsrestsddi.exceptions.ResourceInUseException;
import ma.estem.demowsrestsddi.exceptions.ResourceNotFoundException;
import ma.estem.demowsrestsddi.repositories.FiliereRepository;
import ma.estem.demowsrestsddi.repositories.NoteRepository;
import ma.estem.demowsrestsddi.repositories.NoteRepository.StudentAverage;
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
@AllArgsConstructor
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final NoteRepository noteRepository;
    private final FiliereRepository filiereRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    @PreAuthorize("hasRole('ADMIN')")
    public List<StudentResponse> findAll() {
        return studentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public StudentResponse findById(Long id) {
        Student student = findStudent(id);
        ensureStudentOwnsResource(student);
        return toResponse(student);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<StudentResponse> searchByFirstName(String firstName) {
        return studentRepository.findByPrenomContainingIgnoreCase(firstName).stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR', 'STUDENT')")
    public List<StudentDirectoryResponse> findByFiliere(Long idFiliere) {
        Filiere filiere = findFiliere(idFiliere);
        List<Student> students;
        if (isProfessor()) {
            students = studentRepository.findByFiliereAndProfessorUsername(
                    idFiliere, currentUsername());
        } else if (hasRole("STUDENT")) {
            Student currentStudent = studentRepository.findByUsername(currentUsername())
                    .orElseThrow(() -> new AccessDeniedException(
                            "Le compte authentifié ne correspond pas à un étudiant."
                    ));
            if (currentStudent.getFiliere() == null
                    || !currentStudent.getFiliere().getIdFiliere().equals(idFiliere)) {
                throw new AccessDeniedException(
                        "Un étudiant ne peut consulter que sa propre filière."
                );
            }
            students = List.of(currentStudent);
        } else {
            students = studentRepository.findByFiliere_IdFiliere(idFiliere);
        }
        return students.stream()
                .map(student -> toDirectoryResponse(student, filiere))
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public StudentResponse create(StudentCreateRequest request) {
        ensureUniqueUsername(request.username());
        ensureUniqueEmail(request.emailStudent());
        Filiere filiere = findFiliere(request.filiere().idFiliere());
        Student student = new Student();
        student.setUsername(request.username());
        student.setPassword(passwordEncoder.encode(request.password()));
        student.setFirstNameStudent(request.firstNameStudent());
        student.setLastNameStudent(request.lastNameStudent());
        student.setEmailStudent(request.emailStudent());
        student.setRole(Role.STUDENT);
        student.setFiliere(filiere);
        return toResponse(studentRepository.save(student));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public StudentResponse update(Long id, StudentUpdateRequest request) {
        Student student = findStudent(id);
        ensureStudentOwnsResource(student);

        if (hasRole("STUDENT")
                && (student.getFiliere() == null
                || !student.getFiliere().getIdFiliere()
                .equals(request.filiere().idFiliere()))) {
            throw new AccessDeniedException("Un étudiant ne peut pas changer de filière.");
        }

        if (student.getEmailStudent() == null
                || !student.getEmailStudent().equalsIgnoreCase(request.emailStudent())) {
            ensureEmailAvailable(request.emailStudent(), student.getIdUser());
        }
        student.setFirstNameStudent(request.firstNameStudent());
        student.setLastNameStudent(request.lastNameStudent());
        student.setEmailStudent(request.emailStudent());
        if (hasRole("ADMIN")) {
            student.setFiliere(findFiliere(request.filiere().idFiliere()));
        }
        return toResponse(studentRepository.save(student));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Student student = findStudent(id);
        if (noteRepository.existsByStudent_IdUser(id)) {
            throw new ResourceInUseException(
                    "Impossible de supprimer cet étudiant : des notes lui sont associées."
            );
        }
        studentRepository.delete(student);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public StudentAverageResponse getMoyenne(Long id) {
        Student student = findStudent(id);
        ensureStudentOwnsResource(student);
        double moyenne = calculerMoyenne(id);
        return new StudentAverageResponse(
                student.getIdStudent(),
                student.getFirstNameStudent() + " " + student.getLastNameStudent(),
                moyenne,
                moyenne >= 10 ? "Admis" : "Ajourné"
        );
    }

    @PreAuthorize("hasRole('STUDENT')")
    @Transactional(readOnly = true)
    public List<NoteResponse> getMyNotes() {
        Student student = findCurrentStudent();
        return noteRepository.findByStudent_IdUser(student.getIdUser())
                .stream()
                .map(this::toNoteResponse)
                .toList();
    }

    @PreAuthorize("hasRole('STUDENT')")
    @Transactional(readOnly = true)
    public StudentAverageResponse getMyAverage() {
        Student student = findCurrentStudent();
        double moyenne = calculerMoyenne(student.getIdUser());
        return new StudentAverageResponse(
                student.getIdStudent(),
                student.getFirstNameStudent() + " " + student.getLastNameStudent(),
                moyenne,
                moyenne >= 10 ? "Admis" : "Ajourné"
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    public StudentStatsResponse getStats() {
        List<StudentAverage> averages = noteRepository.findWeightedAveragesByStudent();
        int total = (int) studentRepository.count();
        int studentsWithGrades = averages.size();
        int admitted = 0;
        double totalAverages = 0;

        for (StudentAverage average : averages) {
            double value = average.getWeightedAverage() == null
                    ? 0.0
                    : round(average.getWeightedAverage());
            totalAverages += value;
            if (value >= 10) {
                admitted++;
            }
        }

        double overallAverage = studentsWithGrades > 0
                ? round(totalAverages / studentsWithGrades)
                : 0.0;
        double successRate = studentsWithGrades > 0
                ? Math.round(((double) admitted / studentsWithGrades) * 10000.0) / 100.0
                : 0.0;
        return new StudentStatsResponse(total, admitted, successRate, overallAverage);
    }

    double calculerMoyenne(Long idStudent) {
        List<Note> notes = noteRepository.findByStudent_IdUser(idStudent);
        double sommePonderee = 0;
        double sommeCoefs = 0;
        for (Note note : notes) {
            double coefficient = note.getModule().getCoefficient();
            sommePonderee += note.getValeur() * coefficient;
            sommeCoefs += coefficient;
        }
        return sommeCoefs > 0 ? Math.round((sommePonderee / sommeCoefs) * 100.0) / 100.0 : 0.0;
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", id));
    }

    private Student findCurrentStudent() {
        return studentRepository.findByUsername(currentUserService.username())
                .orElseThrow(() -> new AccessDeniedException(
                        "Le compte authentifié ne correspond pas à un étudiant."
                ));
    }

    private void ensureStudentOwnsResource(Student student) {
        if (hasRole("STUDENT") && !student.getUsername().equals(currentUsername())) {
            throw new AccessDeniedException(
                    "Un étudiant ne peut accéder qu'à ses propres informations."
            );
        }
    }

    private boolean isProfessor() {
        return hasRole("PROFESSEUR");
    }

    private boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }

    private String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new AccessDeniedException("Authentification requise.");
        }
        return authentication.getName();
    }

    private Filiere findFiliere(Long id) {
        return filiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filière", id));
    }

    private void ensureUniqueUsername(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Ce nom d'utilisateur est déjà utilisé.");
        }
    }

    private void ensureUniqueEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Cette adresse email est déjà utilisée.");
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

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private StudentResponse toResponse(Student student) {
        Filiere filiere = student.getFiliere();
        return new StudentResponse(
                student.getIdStudent(),
                student.getUsername(),
                student.getFirstNameStudent(),
                student.getLastNameStudent(),
                student.getEmailStudent(),
                filiere == null ? null : new StudentFiliereResponse(
                        filiere.getIdFiliere(),
                        filiere.getCodeFiliere(),
                        filiere.getNomFiliere())
        );
    }

    private StudentDirectoryResponse toDirectoryResponse(Student student, Filiere filiere) {
        return new StudentDirectoryResponse(
                student.getIdStudent(),
                student.getFirstNameStudent(),
                student.getLastNameStudent(),
                new StudentFiliereResponse(
                        filiere.getIdFiliere(),
                        filiere.getCodeFiliere(),
                        filiere.getNomFiliere()
                )
        );
    }

    private NoteResponse toNoteResponse(Note note) {
        Student student = note.getStudent();
        ma.estem.demowsrestsddi.entities.Module module = note.getModule();
        String fullName = student.getPrenom() == null || student.getPrenom().isBlank()
                ? student.getNom()
                : student.getNom() + " " + student.getPrenom();
        return new NoteResponse(
                note.getIdNote(), note.getValeur(), note.getDateExamen(),
                student.getIdStudent(), fullName,
                module.getIdModule(), module.getNomModule()
        );
    }
}
