package ma.estem.demowsrestsddi.repositories;

import ma.estem.demowsrestsddi.entities.Professeur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfesseurRepository extends JpaRepository<Professeur, Long> {

    Optional<Professeur> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}