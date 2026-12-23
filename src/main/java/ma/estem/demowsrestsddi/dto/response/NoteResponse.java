package ma.estem.demowsrestsddi.dto.response;

import java.time.LocalDate;

public record NoteResponse(
        Long idNote,
        Double valeur,
        LocalDate dateExamen,
        Long idStudent,
        String nomCompletStudent,
        Long idModule,
        String nomModule
) {
}
