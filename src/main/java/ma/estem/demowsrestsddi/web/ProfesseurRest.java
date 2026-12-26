package ma.estem.demowsrestsddi.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.ProfesseurCreateRequest;
import ma.estem.demowsrestsddi.dto.request.ProfesseurUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.ProfesseurResponse;
import ma.estem.demowsrestsddi.dto.response.ModuleResponse;
import ma.estem.demowsrestsddi.dto.response.StudentDirectoryResponse;
import ma.estem.demowsrestsddi.services.ProfesseurService;
import ma.estem.demowsrestsddi.services.ModuleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/professeurs")
@RequiredArgsConstructor
public class ProfesseurRest {

    private final ProfesseurService professeurService;
    private final ModuleService moduleService;

    @GetMapping("/me/modules")
    @PreAuthorize("hasRole('PROFESSEUR')")
    public ResponseEntity<List<ModuleResponse>> getMyModules() {
        return ResponseEntity.ok(moduleService.findMyModulesAsProfessor());
    }

    @GetMapping("/me/etudiants")
    @PreAuthorize("hasRole('PROFESSEUR')")
    public ResponseEntity<List<StudentDirectoryResponse>> getMyStudents() {
        return ResponseEntity.ok(professeurService.findMyStudents());
    }

    @GetMapping
    public ResponseEntity<List<ProfesseurResponse>> getAll() {
        return ResponseEntity.ok(professeurService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfesseurResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(professeurService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ProfesseurResponse> add(
            @Valid @RequestBody ProfesseurCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(professeurService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfesseurResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProfesseurUpdateRequest request) {
        return ResponseEntity.ok(professeurService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        professeurService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
