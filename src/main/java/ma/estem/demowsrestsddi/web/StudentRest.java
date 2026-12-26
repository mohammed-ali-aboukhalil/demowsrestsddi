package ma.estem.demowsrestsddi.web;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.StudentCreateRequest;
import ma.estem.demowsrestsddi.dto.request.StudentUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.StudentAverageResponse;
import ma.estem.demowsrestsddi.dto.response.StudentDirectoryResponse;
import ma.estem.demowsrestsddi.dto.response.StudentResponse;
import ma.estem.demowsrestsddi.dto.response.StudentStatsResponse;
import ma.estem.demowsrestsddi.dto.response.ModuleResponse;
import ma.estem.demowsrestsddi.dto.response.NoteResponse;
import ma.estem.demowsrestsddi.dto.response.StudentRankResponse;
import ma.estem.demowsrestsddi.services.StudentService;
import ma.estem.demowsrestsddi.services.ModuleService;
import ma.estem.demowsrestsddi.services.FiliereService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/students")
@AllArgsConstructor
public class StudentRest {

    private final StudentService studentService;
    private final ModuleService moduleService;
    private final FiliereService filiereService;

    @GetMapping("/me/modules")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<ModuleResponse>> getMyModules() {
        return ResponseEntity.ok(moduleService.findMyModulesAsStudent());
    }

    @GetMapping("/me/notes")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<NoteResponse>> getMyNotes() {
        return ResponseEntity.ok(studentService.getMyNotes());
    }

    @GetMapping("/me/moyenne")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentAverageResponse> getMyAverage() {
        return ResponseEntity.ok(studentService.getMyAverage());
    }

    @GetMapping("/me/classement")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentRankResponse> getMyRanking() {
        return ResponseEntity.ok(filiereService.getMyRanking());
    }

    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {
        return ResponseEntity.ok(studentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.findById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<StudentResponse>> searchByFirstName(@RequestParam String fn) {
        return ResponseEntity.ok(studentService.searchByFirstName(fn));
    }

    @GetMapping("/filiere/{idFiliere}")
    public ResponseEntity<List<StudentDirectoryResponse>> getStudentsByFiliere(
            @PathVariable Long idFiliere
    ) {
        return ResponseEntity.ok(studentService.findByFiliere(idFiliere));
    }

    @PostMapping
    public ResponseEntity<StudentResponse> addStudent(@Valid @RequestBody StudentCreateRequest request) {
        StudentResponse created = studentService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.idStudent())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentUpdateRequest request) {
        return ResponseEntity.ok(studentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/moyenne")
    public ResponseEntity<StudentAverageResponse> getMoyenneStudent(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getMoyenne(id));
    }

    @GetMapping("/stats")
    public ResponseEntity<StudentStatsResponse> getStats() {
        return ResponseEntity.ok(studentService.getStats());
    }
}
