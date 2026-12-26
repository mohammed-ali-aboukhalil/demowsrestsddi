package ma.estem.demowsrestsddi.repositories;

import ma.estem.demowsrestsddi.entities.Note;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    @Override
    @EntityGraph(attributePaths = {"student", "module"})
    List<Note> findAll();

    @EntityGraph(attributePaths = {"student", "module"})
    List<Note> findByStudent_IdUser(Long idStudent);

    @EntityGraph(attributePaths = {"student", "module"})
    @Query("""
            SELECT n
            FROM Note n
            WHERE n.module.professeur.username = :professeurUsername
              AND n.student.filiere.idFiliere = n.module.filiere.idFiliere
            """)
    List<Note> findByModuleProfessorAndStudentFiliere(
            @Param("professeurUsername") String username
    );

    boolean existsByStudent_IdUser(Long idStudent);

    boolean existsByModule_IdModule(Long idModule);

    @EntityGraph(attributePaths = {"student", "module"})
    @Query("""
            SELECT n
            FROM Note n
            WHERE n.student.idUser = :studentId
              AND n.module.professeur.username = :professeurUsername
              AND n.student.filiere.idFiliere = n.module.filiere.idFiliere
            """)
    List<Note> findByStudentAndProfesseurUsername(
            @Param("studentId") Long studentId,
            @Param("professeurUsername") String professeurUsername
    );

    @Query("""
            SELECT n.student.idUser AS studentId,
                   CASE
                       WHEN SUM(n.module.coefficient) > 0
                       THEN SUM(n.valeur * n.module.coefficient)
                            / SUM(n.module.coefficient)
                       ELSE 0.0
                   END AS weightedAverage
            FROM Note n
            GROUP BY n.student.idUser
            """)
    List<StudentAverage> findWeightedAveragesByStudent();

    interface StudentAverage {

        Long getStudentId();

        Double getWeightedAverage();
    }
}