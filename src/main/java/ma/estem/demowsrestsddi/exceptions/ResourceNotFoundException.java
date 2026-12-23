package ma.estem.demowsrestsddi.exceptions;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " introuvable avec l'identifiant : " + id);
    }
}
