package ma.estem.demowsrestsddi.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "PROFESSEUR")
@PrimaryKeyJoinColumn(name = "ID_PROFESSEUR")
@Getter
@Setter
@ToString(callSuper = true)
@NoArgsConstructor
public class Professeur extends User {

    @Column(name = "SPECIALITE")
    private String specialite;

    public Long getIdProfesseur() {
        return getIdUser();
    }

    public void setIdProfesseur(Long idProfesseur) {
        setIdUser(idProfesseur);
    }

    public String getNomProfesseur() {
        return getNom();
    }

    public void setNomProfesseur(String nomProfesseur) {
        setNom(nomProfesseur);
    }
}