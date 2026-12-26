package ma.estem.demowsrestsddi.repositories;

import ma.estem.demowsrestsddi.entities.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Override
    @EntityGraph(attributePaths = "filiere")
    List<Student> findAll();

    List<Student> findByPrenomContainingIgnoreCase(String prenom);

    List<Student> findByFiliere_IdFiliere(Long idFiliere);

    boolean existsByFiliere_IdFiliere(Long idFiliere);

    @Query("""
            SELECT s.idUser AS studentId,
                   s.prenom AS firstName,
                   s.nom AS lastName,
                   CASE
                       WHEN SUM(n.module.coefficient) > 0
                       THEN SUM(n.valeur * n.module.coefficient)
                            / SUM(n.module.coefficient)
                       ELSE 0.0
                   END AS weightedAverage
            FROM Student s
            LEFT JOIN Note n ON n.student = s
            WHERE s.filiere.idFiliere = :filiereId
            GROUP BY s.idUser, s.prenom, s.nom
            """)
    List<StudentRanking> findRankingByFiliereId(@Param("filiereId") Long filiereId);

    interface StudentRanking {

        Long getStudentId();

        String getFirstName();

        String getLastName();

        Double getWeightedAverage();
    }

    @EntityGraph(attributePaths = "filiere")
    @Query("""
            SELECT DISTINCT s
            FROM Student s, Module m
            WHERE s.filiere.idFiliere = m.filiere.idFiliere
              AND m.professeur.username = :professeurUsername
            """)
    List<Student> findByProfessorUsername(
            @Param("professeurUsername") String professeurUsername
    );

    @Query("""
            SELECT DISTINCT s
            FROM Student s, Module m
            WHERE s.filiere.idFiliere = m.filiere.idFiliere
              AND m.professeur.username = :professeurUsername
              AND LOWER(s.prenom) LIKE LOWER(CONCAT('%', :firstName, '%'))
            """)
    List<Student> findByProfessorUsernameAndFirstName(
            @Param("professeurUsername") String professeurUsername,
            @Param("firstName") String firstName
    );

    @Query("""
            SELECT DISTINCT s
            FROM Student s, Module m
            WHERE s.filiere.idFiliere = :filiereId
              AND m.filiere.idFiliere = :filiereId
              AND m.professeur.username = :professeurUsername
            """)
    List<Student> findByFiliereAndProfessorUsername(
            @Param("filiereId") Long filiereId,
            @Param("professeurUsername") String professeurUsername
    );

    @Query("""
            SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
            FROM Student s, Module m
            WHERE s.idUser = :studentId
              AND s.filiere.idFiliere = m.filiere.idFiliere
              AND m.professeur.username = :professeurUsername
            """)
    boolean existsInProfessorFiliere(
            @Param("studentId") Long studentId,
            @Param("professeurUsername") String professeurUsername
    );

    Optional<Student> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}