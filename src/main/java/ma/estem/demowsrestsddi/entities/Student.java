package ma.estem.demowsrestsddi.entities; // Package des entités

import jakarta.persistence.*; // Annotations JPA pour le mapping objet-relationnel
import lombok.*; // Annotations Lombok pour éviter le code répétitif

@Entity // Déclare la classe comme table en base de données
@Table(name = "STUDENT") // Nom de la table dans MySQL
@PrimaryKeyJoinColumn(name = "ID_STUDENT")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Student extends User {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_FILIERE")
    @ToString.Exclude
    private Filiere filiere; // Objet Filiere associé à cet étudiant

    public Long getIdStudent() {
        return getIdUser();
    }

    public void setIdStudent(Long idStudent) {
        setIdUser(idStudent);
    }

    public String getFirstNameStudent() {
        return getPrenom();
    }

    public void setFirstNameStudent(String firstNameStudent) {
        setPrenom(firstNameStudent);
    }

    public String getLastNameStudent() {
        return getNom();
    }

    public void setLastNameStudent(String lastNameStudent) {
        setNom(lastNameStudent);
    }

    public String getEmailStudent() {
        return getEmail();
    }

    public void setEmailStudent(String emailStudent) {
        setEmail(emailStudent);
    }
}