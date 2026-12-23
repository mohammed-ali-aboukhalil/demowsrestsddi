package ma.estem.demowsrestsddi.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.FiliereCreateRequest;
import ma.estem.demowsrestsddi.dto.request.FiliereUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.ClassementResponse;
import ma.estem.demowsrestsddi.dto.response.FiliereResponse;
import ma.estem.demowsrestsddi.services.FiliereService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/filieres")
@RequiredArgsConstructor
public class FiliereRest {

    private final FiliereService filiereService;

    @GetMapping
    public List<FiliereResponse> getAllFilieres() {
        return filiereService.findAll();
    }

    @GetMapping("/{id}")
    public FiliereResponse getFiliereById(@PathVariable Long id) {
        return filiereService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public FiliereResponse addFiliere(@Valid @RequestBody FiliereCreateRequest request) {
        return filiereService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public FiliereResponse updateFiliere(
            @PathVariable Long id,
            @Valid @RequestBody FiliereUpdateRequest request
    ) {
        return filiereService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteFiliere(@PathVariable Long id) {
        filiereService.delete(id);
    }

    @GetMapping("/{id}/classement")
    public List<ClassementResponse> getClassementFiliere(@PathVariable Long id) {
        return filiereService.getClassement(id);
    }
}
