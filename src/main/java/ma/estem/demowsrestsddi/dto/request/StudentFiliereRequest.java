package ma.estem.demowsrestsddi.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StudentFiliereRequest(
        @NotNull(message = "L'identifiant de la filière est obligatoire")
        @Positive(message = "L'identifiant de la filière doit être positif")
        Long idFiliere
) {
}
