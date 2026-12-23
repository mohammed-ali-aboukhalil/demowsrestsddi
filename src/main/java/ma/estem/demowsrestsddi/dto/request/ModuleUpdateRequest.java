package ma.estem.demowsrestsddi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ModuleUpdateRequest(
        @NotBlank(message = "Le nom du module est obligatoire.")
        @Size(max = 255)
        String nomModule,

        @NotNull(message = "Le coefficient est obligatoire.")
        @Positive(message = "Le coefficient doit être positif.")
        Double coefficient,

        @NotNull(message = "La filière est obligatoire.")
        @Positive(message = "L'identifiant de la filière doit être positif.")
        Long idFiliere,

        @NotNull(message = "Le professeur est obligatoire.")
        @Positive(message = "L'identifiant du professeur doit être positif.")
        Long idProfesseur
) {
}
