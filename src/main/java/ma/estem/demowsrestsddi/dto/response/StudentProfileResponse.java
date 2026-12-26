package ma.estem.demowsrestsddi.dto.response;

public record StudentProfileResponse(
        Long idStudent,
        String username,
        String firstNameStudent,
        String lastNameStudent,
        String emailStudent,
        StudentFiliereResponse filiere,
        String role
) {
}
