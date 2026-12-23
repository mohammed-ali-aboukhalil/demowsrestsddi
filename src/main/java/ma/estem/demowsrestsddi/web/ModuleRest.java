package ma.estem.demowsrestsddi.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.ModuleCreateRequest;
import ma.estem.demowsrestsddi.dto.request.ModuleUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.ModuleResponse;
import ma.estem.demowsrestsddi.services.ModuleService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/modules")
@RequiredArgsConstructor
public class ModuleRest {

    private final ModuleService moduleService;

    @GetMapping
    public List<ModuleResponse> getAll() {
        return moduleService.findAll();
    }

    @GetMapping("/filiere/{idFiliere}")
    public List<ModuleResponse> getByFiliere(@PathVariable Long idFiliere) {
        return moduleService.findByFiliere(idFiliere);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ModuleResponse add(@Valid @RequestBody ModuleCreateRequest request) {
        return moduleService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ModuleResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ModuleUpdateRequest request
    ) {
        return moduleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        moduleService.delete(id);
    }
}
