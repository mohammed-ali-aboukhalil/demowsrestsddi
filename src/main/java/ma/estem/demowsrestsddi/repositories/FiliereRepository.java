package ma.estem.demowsrestsddi.repositories; // Package des repositories

import ma.estem.demowsrestsddi.entities.Filiere; // Importe l'entité Filiere
import org.springframework.data.jpa.repository.JpaRepository; // Interface Spring Data JPA contenant le CRUD de base

import java.util.Optional;

// Hérite de JpaRepository<Entité, TypeDeLaCléPrimaire> : fournit save, findAll, findById, deleteById...
public interface FiliereRepository extends JpaRepository<Filiere, Long> {
    Optional<Filiere> findByCodeFiliere(String codeFiliere);

    boolean existsByCodeFiliere(String codeFiliere);
}