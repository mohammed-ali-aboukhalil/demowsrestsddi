package ma.estem.demowsrestsddi.dto.response;

public record StudentStatsResponse(
        int totalEtudiants,
        int nombreAdmis,
        double tauxReussitePourcent,
        double moyenneGenerale
) {
}
