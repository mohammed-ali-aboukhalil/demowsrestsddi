package ma.estem.demowsrestsddi.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record NoteCreateRequest(
        @NotNull(message = "La valeur de la note est obligatoire.")
        @DecimalMin(value = "0.0", message = "La note ne peut pas être négative.")
        @DecimalMax(value = "20.0", message = "La note ne peut pas dépasser 20.")
        Double valeur,

        @NotNull(message = "La date d'examen est obligatoire.")
        @PastOrPresent(message = "La date d'examen ne peut pas être dans le futur.")
        LocalDate dateExamen,

        @NotNull(message = "L'identifiant de l'étudiant est obligatoire.")
        @Positive(message = "L'identifiant de l'étudiant doit être positif.")
        Long idStudent,

        @NotNull(message = "L'identifiant du module est obligatoire.")
        @Positive(message = "L'identifiant du module doit être positif.")
        Long idModule
) {
}
