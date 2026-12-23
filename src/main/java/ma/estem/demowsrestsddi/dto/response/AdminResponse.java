package ma.estem.demowsrestsddi.dto.response;

public record AdminResponse(
        Long idAdmin,
        String username,
        String nom,
        String prenom,
        String email,
        String role
) {
}
