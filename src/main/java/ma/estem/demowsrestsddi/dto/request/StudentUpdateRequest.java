package ma.estem.demowsrestsddi.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentUpdateRequest(
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 100)
        String firstNameStudent,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100)
        String lastNameStudent,

        @NotBlank(message = "L'adresse email est obligatoire")
        @Email(message = "L'adresse email est invalide")
        @Size(max = 255, message = "L'adresse email ne doit pas dépasser 255 caractères")
        String emailStudent,

        @NotNull(message = "La filière est obligatoire")
        @Valid
        StudentFiliereRequest filiere
) {
}
