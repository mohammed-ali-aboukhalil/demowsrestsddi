package ma.estem.demowsrestsddi.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record LoginResponse(
        boolean success,
        String message,
        Long idUser,
        String username,
        String nomComplet,
        String role,
        String accessToken,
        String tokenType,
        Long expiresIn
) {
    public LoginResponse(
            boolean success,
            String message,
            Long idUser,
            String username,
            String nomComplet,
            String role
    ) {
        this(success, message, idUser, username, nomComplet, role, null, null, null);
    }
}
