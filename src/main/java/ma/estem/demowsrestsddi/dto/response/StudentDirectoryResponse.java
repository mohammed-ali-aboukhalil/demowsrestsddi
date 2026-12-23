package ma.estem.demowsrestsddi.dto.response;

public record StudentDirectoryResponse(
        Long idStudent,
        String firstNameStudent,
        String lastNameStudent,
        StudentFiliereResponse filiere
) {
}
