package ma.estem.demowsrestsddi.config;

import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.entities.Admin;
import ma.estem.demowsrestsddi.entities.Filiere;
import ma.estem.demowsrestsddi.entities.Note;
import ma.estem.demowsrestsddi.entities.Professeur;
import ma.estem.demowsrestsddi.entities.Student;
import ma.estem.demowsrestsddi.enums.Role;
import ma.estem.demowsrestsddi.repositories.FiliereRepository;
import ma.estem.demowsrestsddi.repositories.ModuleRepository;
import ma.estem.demowsrestsddi.repositories.NoteRepository;
import ma.estem.demowsrestsddi.repositories.ProfesseurRepository;
import ma.estem.demowsrestsddi.repositories.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final FiliereRepository filiereRepository;
    private final ProfesseurRepository professeurRepository;
    private final ModuleRepository moduleRepository;
    private final NoteRepository noteRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (filiereRepository.count() != 0) {
            return;
        }

        Filiere f1 = filiereRepository.save(
                new Filiere(null, "SDDI", "Sciences de Données", null));
        Filiere f2 = filiereRepository.save(
                new Filiere(null, "GI", "Génie Informatique", null));

        Student s1 = studentRepository.save(
                createStudent("ikram", "Ikram", "Alami", "ikram@estem.ma", f1));
        Student s2 = studentRepository.save(
                createStudent("taha", "Taha", "Tazi", "taha@estem.ma", f1));
        studentRepository.save(
                createStudent("malika", "Malika", "Bennani", "malika@estem.ma", f2));

        Professeur p1 = professeurRepository.save(createProfesseur(
                "benali", "Benali", "Pr.", "Pr. Benali", "Web Services", "benali@estem.ma"));
        Professeur p2 = professeurRepository.save(createProfesseur(
                "chraibi", "Chraibi", "Pr.", "Pr. Chraibi",
                "Base de Données", "chraibi@estem.ma"));

        ma.estem.demowsrestsddi.entities.Module m1 = moduleRepository.save(
                new ma.estem.demowsrestsddi.entities.Module(
                        null, "Spring Boot REST", 3.0, f1, p1));
        ma.estem.demowsrestsddi.entities.Module m2 = moduleRepository.save(
                new ma.estem.demowsrestsddi.entities.Module(
                        null, "MySQL Avancé", 2.0, f1, p2));

        noteRepository.save(new Note(null, 16.5, LocalDate.of(2026, 11, 20), s1, m1));
        noteRepository.save(new Note(null, 14.0, LocalDate.of(2026, 11, 22), s1, m2));
        noteRepository.save(new Note(null, 18.0, LocalDate.of(2026, 11, 20), s2, m1));
        noteRepository.save(new Note(null, 15.0, LocalDate.of(2026, 11, 22), s2, m2));
    }

    private Student createStudent(
            String username,
            String firstName,
            String lastName,
            String email,
            Filiere filiere
    ) {
        Student student = new Student();
        student.setUsername(username);
        student.setPassword(passwordEncoder.encode("change-me"));
        student.setNom(lastName);
        student.setPrenom(firstName);
        student.setEmail(email);
        student.setRole(Role.STUDENT);
        student.setFiliere(filiere);
        return student;
    }

    private Professeur createProfesseur(
            String username,
            String lastName,
            String firstName,
            String displayName,
            String specialite,
            String email
    ) {
        Professeur professeur = new Professeur();
        professeur.setUsername(username);
        professeur.setPassword(passwordEncoder.encode("change-me"));
        professeur.setNom(lastName);
        professeur.setPrenom(firstName);
        professeur.setEmail(email);
        professeur.setRole(Role.PROFESSEUR);
        professeur.setNomProfesseur(displayName);
        professeur.setSpecialite(specialite);
        return professeur;
    }
}
