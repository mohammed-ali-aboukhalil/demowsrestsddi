package ma.estem.demowsrestsddi.dto.response;

public record ProfesseurResponse(
        Long idProfesseur,
        String username,
        String nom,
        String prenom,
        String email,
        String specialite,
        String role
) {
}
