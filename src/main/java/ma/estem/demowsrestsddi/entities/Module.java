package ma.estem.demowsrestsddi.entities; // Package des entités

import jakarta.persistence.*; // Annotations JPA
import lombok.*; // Annotations Lombok

@Entity // Déclare la classe comme table
@Table(name = "MODULE") // Nom de la table dans MySQL
@Getter @Setter @ToString @NoArgsConstructor @AllArgsConstructor // Génère getters, setters, toString et constructeurs
public class Module {

    @Id // Clé primaire
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrémentation
    @Column(name = "ID_MODULE") // Nom de la colonne clé primaire
    private Long idModule; // Identifiant unique du module

    @Column(name = "NOM_MODULE", nullable = false) // Nom de la colonne pour le nom du module
    private String nomModule; // Intitulé du module (ex: "Spring Boot REST")

    @Column(name = "COEFFICIENT", nullable = false) // Nom de la colonne pour le coefficient
    private double coefficient; // Poids du module pour le calcul de la moyenne pondérée

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_FILIERE", nullable = false)
    @ToString.Exclude
    private Filiere filiere; // Filière à laquelle appartient ce module

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PROFESSEUR", nullable = false)
    @ToString.Exclude
    private Professeur professeur; // Professeur responsable du module
}