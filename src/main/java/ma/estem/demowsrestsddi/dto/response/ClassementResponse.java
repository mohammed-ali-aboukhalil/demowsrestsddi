package ma.estem.demowsrestsddi.dto.response;

public record ClassementResponse(
        Long idStudent,
        String nomComplet,
        double moyenne,
        int rang
) {
}
