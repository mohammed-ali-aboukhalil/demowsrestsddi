package ma.estem.demowsrestsddi;

import ma.estem.demowsrestsddi.entities.Admin;
import ma.estem.demowsrestsddi.entities.Filiere;
import ma.estem.demowsrestsddi.entities.Module;
import ma.estem.demowsrestsddi.entities.Note;
import ma.estem.demowsrestsddi.entities.Professeur;
import ma.estem.demowsrestsddi.entities.Student;
import ma.estem.demowsrestsddi.enums.Role;
import ma.estem.demowsrestsddi.repositories.AdminRepository;
import ma.estem.demowsrestsddi.repositories.FiliereRepository;
import ma.estem.demowsrestsddi.repositories.ModuleRepository;
import ma.estem.demowsrestsddi.repositories.NoteRepository;
import ma.estem.demowsrestsddi.repositories.ProfesseurRepository;
import ma.estem.demowsrestsddi.repositories.StudentRepository;
import ma.estem.demowsrestsddi.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MultiRoleApiIntegrationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtService jwtService;
    @Autowired private AdminRepository adminRepository;
    @Autowired private ProfesseurRepository professeurRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private FiliereRepository filiereRepository;
    @Autowired private ModuleRepository moduleRepository;
    @Autowired private NoteRepository noteRepository;

    private Admin admin;
    private Professeur professeur;
    private Professeur otherProfesseur;
    private Student student;
    private Student otherStudent;
    private Filiere filiere;
    private Filiere otherFiliere;
    private Module ownModule;
    private Module otherModule;
    private Note ownNote;
    private Note otherProfessorNote;

    @BeforeEach
    void setUp() {
        noteRepository.deleteAll();
        moduleRepository.deleteAll();
        studentRepository.deleteAll();
        professeurRepository.deleteAll();
        adminRepository.deleteAll();
        filiereRepository.deleteAll();

        filiere = filiereRepository.save(new Filiere(null, "SDDI", "Sciences de Données", null));
        otherFiliere = filiereRepository.save(
                new Filiere(null, "GI", "Génie Informatique", null));

        admin = adminRepository.save(createAdmin("admin"));
        professeur = professeurRepository.save(createProfesseur("prof1"));
        otherProfesseur = professeurRepository.save(createProfesseur("prof2"));
        student = studentRepository.save(createStudent("student1", filiere));
        otherStudent = studentRepository.save(createStudent("student2", filiere));
        Student remoteStudent = studentRepository.save(createStudent("student3", otherFiliere));

        ownModule = moduleRepository.save(new Module(
                null, "Module professeur 1", 3.0, filiere, professeur));
        moduleRepository.save(new Module(
                null, "Second module professeur 1", 1.0, filiere, professeur));
        otherModule = moduleRepository.save(new Module(
                null, "Module professeur 2", 2.0, filiere, otherProfesseur));
        moduleRepository.save(new Module(
                null, "Module filière distante", 1.0, otherFiliere, professeur));

        ownNote = noteRepository.save(new Note(
                null, 16.0, LocalDate.now().minusDays(1), student, ownModule));
        otherProfessorNote = noteRepository.save(new Note(
                null, 12.0, LocalDate.now().minusDays(1), student, otherModule));
        noteRepository.save(new Note(
                null, 10.0, LocalDate.now().minusDays(1), otherStudent, ownModule));
        noteRepository.save(new Note(
                null, 19.0, LocalDate.now().minusDays(1), remoteStudent, ownModule));
    }

    @Test
    void currentProfileUsesAuthenticatedUserAndReturnsRoleDtoWithoutCredentials() throws Exception {
        mockMvc.perform(get("/auth/me").header("Authorization", bearer(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idStudent").value(student.getIdStudent()))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(get("/auth/me").header("Authorization", bearer(professeur)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProfesseur").value(professeur.getIdProfesseur()))
                .andExpect(jsonPath("$.role").value("PROFESSEUR"))
                .andExpect(jsonPath("$.specialite").value("Informatique"));

        mockMvc.perform(get("/auth/me").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAdmin").value(admin.getIdAdmin()))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void professorOnlySeesOwnedModulesStudentsAndNotesAndCannotManageForeignModuleNotes()
            throws Exception {
        String authorization = bearer(professeur);

        mockMvc.perform(get("/professeurs/me/modules").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.idModule == " + otherModule.getIdModule() + ")]")
                        .isEmpty());
        mockMvc.perform(get("/modules").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.idModule == " + otherModule.getIdModule() + ")]")
                        .isEmpty());
        mockMvc.perform(get("/modules/filiere/" + filiere.getIdFiliere())
                        .header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[?(@.idModule == " + otherModule.getIdModule() + ")]")
                        .isEmpty());

        mockMvc.perform(get("/professeurs/me/etudiants").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.idStudent == " + otherStudent.getIdStudent() + ")]")
                        .isNotEmpty());
        mockMvc.perform(get("/filieres/" + filiere.getIdFiliere() + "/classement")
                        .header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/notes/mine").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[?(@.idModule == " + otherModule.getIdModule() + ")]")
                        .isEmpty());

        mockMvc.perform(get("/notes/student/" + student.getIdStudent())
                        .header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idModule").value(ownModule.getIdModule()));

        mockMvc.perform(get("/professeurs/" + otherProfesseur.getIdProfesseur())
                        .header("Authorization", authorization))
                .andExpect(status().isForbidden());

        String foreignNote = """
                {"valeur":15,"dateExamen":"2025-01-01","idStudent":%d,"idModule":%d}
                """.formatted(student.getIdStudent(), otherModule.getIdModule());
        mockMvc.perform(post("/notes")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(foreignNote))
                .andExpect(status().isForbidden());

        String update = """
                {"valeur":15,"dateExamen":"2025-01-01","idStudent":%d,"idModule":%d}
                """.formatted(student.getIdStudent(), otherModule.getIdModule());
        mockMvc.perform(put("/notes/" + otherProfessorNote.getIdNote())
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(update))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/notes/" + otherProfessorNote.getIdNote())
                        .header("Authorization", authorization))
                .andExpect(status().isForbidden());

        String ownNoteRequest = """
                {"valeur":15,"dateExamen":"%s","idStudent":%d,"idModule":%d}
                """.formatted(LocalDate.now().minusDays(1), student.getIdStudent(),
                ownModule.getIdModule());
        mockMvc.perform(post("/notes")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ownNoteRequest))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/notes/" + ownNote.getIdNote())
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ownNoteRequest))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/notes/" + ownNote.getIdNote())
                        .header("Authorization", authorization))
                .andExpect(status().isNoContent());
    }

    @Test
    void studentOnlySeesOwnNotesAverageModulesAndMinimalPersonalRank() throws Exception {
        String authorization = bearer(student);

        mockMvc.perform(get("/students/me/modules").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
        mockMvc.perform(get("/modules").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.idFiliere == " + otherFiliere.getIdFiliere() + ")]")
                        .isEmpty());
        mockMvc.perform(get("/modules/filiere/" + otherFiliere.getIdFiliere())
                        .header("Authorization", authorization))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/students/me/notes").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[?(@.idStudent == " + otherStudent.getIdStudent() + ")]")
                        .isEmpty());

        mockMvc.perform(get("/students/me/moyenne").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idStudent").value(student.getIdStudent()));

        mockMvc.perform(get("/students/me/classement").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idStudent").value(student.getIdStudent()))
                .andExpect(jsonPath("$.rang").value(1))
                .andExpect(jsonPath("$.nomComplet").doesNotExist());

        mockMvc.perform(get("/filieres/" + filiere.getIdFiliere() + "/classement")
                        .header("Authorization", authorization))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/students/filiere/" + filiere.getIdFiliere())
                        .header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idStudent").value(student.getIdStudent()));

        mockMvc.perform(get("/students/filiere/" + otherFiliere.getIdFiliere())
                        .header("Authorization", authorization))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/notes/student/" + otherStudent.getIdStudent())
                        .header("Authorization", authorization))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/students/" + otherStudent.getIdStudent() + "/moyenne")
                        .header("Authorization", authorization))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/students/" + otherStudent.getIdStudent())
                        .header("Authorization", authorization))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/students/stats").header("Authorization", authorization))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/students/me/modules")
                        .header("Authorization", bearer(professeur)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/students/stats")
                        .header("Authorization", bearer(professeur)))
                .andExpect(status().isForbidden());

        String deniedNote = """
                {"valeur":15,"dateExamen":"2025-01-01","idStudent":%d,"idModule":%d}
                """.formatted(student.getIdStudent(), ownModule.getIdModule());
        mockMvc.perform(post("/notes")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deniedNote))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminRightsRemainAndMissingOrInvalidJwtIsRejected() throws Exception {
        String authorization = bearer(admin);
        mockMvc.perform(get("/admins").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/students").header("Authorization", authorization))
                .andExpect(status().isOk());
        mockMvc.perform(get("/students/stats").header("Authorization", authorization))
                .andExpect(status().isOk());
        mockMvc.perform(get("/modules").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
        mockMvc.perform(get("/notes").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
        mockMvc.perform(get("/filieres/" + filiere.getIdFiliere() + "/classement")
                        .header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/auth/me").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", not(containsString("invalid"))));
    }

    @Test
    void lastAdministratorCannotBeDeleted() throws Exception {
        mockMvc.perform(delete("/admins/" + admin.getIdAdmin())
                        .header("Authorization", bearer(admin)))
                .andExpect(status().isConflict());

        String newAdmin = """
                {"username":"admin2","password":"test-password-2","nom":"Admin",
                 "prenom":"Second","email":"admin2@test.invalid"}
                """;
        mockMvc.perform(post("/admins")
                        .header("Authorization", bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newAdmin))
                .andExpect(status().isCreated());

        Admin secondAdmin = adminRepository.findByUsername("admin2").orElseThrow();
        mockMvc.perform(delete("/admins/" + admin.getIdAdmin())
                        .header("Authorization", bearer(admin)))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/admins/" + secondAdmin.getIdAdmin())
                        .header("Authorization", bearer(secondAdmin)))
                .andExpect(status().isConflict());
    }

    private String bearer(ma.estem.demowsrestsddi.entities.User user) {
        return "Bearer " + jwtService.generateToken(user);
    }

    private Admin createAdmin(String username) {
        Admin user = new Admin();
        user.setUsername(username);
        user.setPassword("test-only-password");
        user.setNom("Admin");
        user.setPrenom("Test");
        user.setEmail(username + "@test.invalid");
        user.setRole(Role.ADMIN);
        return user;
    }

    private Professeur createProfesseur(String username) {
        Professeur user = new Professeur();
        user.setUsername(username);
        user.setPassword("test-only-password");
        user.setNom(username);
        user.setPrenom("Prof");
        user.setEmail(username + "@test.invalid");
        user.setRole(Role.PROFESSEUR);
        user.setSpecialite("Informatique");
        return user;
    }

    private Student createStudent(String username, Filiere assignedFiliere) {
        Student user = new Student();
        user.setUsername(username);
        user.setPassword("test-only-password");
        user.setNom(username);
        user.setPrenom("Student");
        user.setEmail(username + "@test.invalid");
        user.setRole(Role.STUDENT);
        user.setFiliere(assignedFiliere);
        return user;
    }
}
