package ma.estem.demowsrestsddi.dto.response;

public record ModuleResponse(
        Long idModule,
        String nomModule,
        Double coefficient,
        Long idFiliere,
        String nomFiliere,
        Long idProfesseur,
        String nomProfesseur
) {
}
