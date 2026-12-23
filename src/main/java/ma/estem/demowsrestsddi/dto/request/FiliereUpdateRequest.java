package ma.estem.demowsrestsddi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FiliereUpdateRequest(
        @NotBlank(message = "Le code de la filière est obligatoire.")
        @Size(max = 50)
        String codeFiliere,

        @NotBlank(message = "Le nom de la filière est obligatoire.")
        @Size(max = 150)
        String nomFiliere
) {
}
