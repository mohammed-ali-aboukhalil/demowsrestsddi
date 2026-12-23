package ma.estem.demowsrestsddi.dto.response;

public record StudentAverageResponse(
        Long idStudent,
        String nomComplet,
        double moyenne,
        String statut
) {
}
