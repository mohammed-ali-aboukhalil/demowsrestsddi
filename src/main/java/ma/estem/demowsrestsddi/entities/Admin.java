package ma.estem.demowsrestsddi.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "ADMIN")
@PrimaryKeyJoinColumn(name = "ID_ADMIN")
@Getter
@Setter
@ToString(callSuper = true)
@NoArgsConstructor
public class Admin extends User {

    public Long getIdAdmin() {
        return getIdUser();
    }

    public void setIdAdmin(Long idAdmin) {
        setIdUser(idAdmin);
    }

    public String getNomComplet() {
        return (getPrenom() == null || getPrenom().isBlank())
                ? getNom()
                : getNom() + " " + getPrenom();
    }

    public void setNomComplet(String nomComplet) {
        if (nomComplet != null) {
            setNom(nomComplet);
        }
    }
}