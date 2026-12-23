package ma.estem.demowsrestsddi.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfesseurUpdateRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100)
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 100)
        String prenom,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'adresse email est invalide")
        @Size(max = 255, message = "L'adresse email ne peut pas dépasser 255 caractères")
        String email,

        @NotBlank(message = "La spécialité est obligatoire")
        @Size(max = 100)
        String specialite
) {
}
