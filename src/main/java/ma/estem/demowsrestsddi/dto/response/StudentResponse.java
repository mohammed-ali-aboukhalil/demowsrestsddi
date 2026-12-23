package ma.estem.demowsrestsddi.dto.response;

public record StudentResponse(
        Long idStudent,
        String username,
        String firstNameStudent,
        String lastNameStudent,
        String emailStudent,
        StudentFiliereResponse filiere
) {
}
