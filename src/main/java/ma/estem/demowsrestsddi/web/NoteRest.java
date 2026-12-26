package ma.estem.demowsrestsddi.web;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import ma.estem.demowsrestsddi.dto.request.NoteCreateRequest;
import ma.estem.demowsrestsddi.dto.request.NoteUpdateRequest;
import ma.estem.demowsrestsddi.dto.response.NoteResponse;
import ma.estem.demowsrestsddi.services.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notes")
@AllArgsConstructor
public class NoteRest {

    private final NoteService noteService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<NoteResponse> getAll() {
        return noteService.findAll();
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('PROFESSEUR')")
    public List<NoteResponse> getMyNotes() {
        return noteService.findMyNotes();
    }

    @GetMapping("/student/{idStudent}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR', 'STUDENT')")
    public List<NoteResponse> getByStudent(@PathVariable Long idStudent) {
        return noteService.findByStudent(idStudent);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR')")
    public NoteResponse add(@Valid @RequestBody NoteCreateRequest request) {
        return noteService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR')")
    public NoteResponse update(
            @PathVariable Long id,
            @Valid @RequestBody NoteUpdateRequest request
    ) {
        return noteService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR')")
    public void delete(@PathVariable Long id) {
        noteService.delete(id);
    }
}
