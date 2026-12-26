package ma.estem.demowsrestsddi.dto.response;

public record StudentRankResponse(
        Long idStudent,
        double moyenne,
        int rang
) {
}
