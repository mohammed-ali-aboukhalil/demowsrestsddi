package ma.estem.demowsrestsddi.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ADMIN")
@Getter @Setter @ToString @NoArgsConstructor @AllArgsConstructor
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ADMIN")
    private Long idAdmin;

    @Column(name = "USERNAME", unique = true, nullable = false)
    private String username;

    @Column(name = "PASSWORD", nullable = false)
    private String password;

    @Column(name = "NOM_COMPLET")
    private String nomComplet;

    @Column(name = "ROLE")
    private String role; // Seul "ADMIN" sera autorisé à se connecter
}