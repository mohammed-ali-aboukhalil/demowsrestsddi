package ma.estem.demowsrestsddi.repositories; // Package des repositories

import ma.estem.demowsrestsddi.entities.Module; // Importe l'entité Module
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository; // Interface CRUD de Spring Data JPA

import java.util.List; // Importe le type List

// Interface DAO pour la table MODULE
public interface ModuleRepository extends JpaRepository<Module, Long> {
    @Override
    @EntityGraph(attributePaths = {"filiere", "professeur"})
    List<Module> findAll();

    @EntityGraph(attributePaths = {"filiere", "professeur"})
    List<Module> findByFiliereIdFiliere(Long idFiliere); // Récupère tous les modules rattachés à une filière donnée

    @EntityGraph(attributePaths = {"filiere", "professeur"})
    List<Module> findByFiliere_IdFiliereAndProfesseur_Username(
            Long idFiliere,
            String username
    );

    @EntityGraph(attributePaths = {"filiere", "professeur"})
    List<Module> findByProfesseur_Username(String username);

    boolean existsByFiliere_IdFiliereAndProfesseur_Username(
            Long idFiliere,
            String professeurUsername
    );

    boolean existsByFiliere_IdFiliere(Long idFiliere);

    boolean existsByProfesseur_IdUser(Long idProfesseur);
}