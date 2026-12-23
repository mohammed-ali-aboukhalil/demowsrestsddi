package ma.estem.demowsrestsddi.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentCreateRequest(
        @NotBlank(message = "Le nom d'utilisateur est obligatoire")
        @Size(min = 3, max = 50, message = "Le username doit contenir entre 3 et 50 caractères")
        String username,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 100, message = "Le mot de passe doit contenir entre 8 et 100 caractères")
        String password,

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
