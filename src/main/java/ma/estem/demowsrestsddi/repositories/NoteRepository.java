package ma.estem.demowsrestsddi.repositories;

import ma.estem.demowsrestsddi.entities.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByStudent_IdUser(Long idStudent);

    boolean existsByStudent_IdUser(Long idStudent);

    boolean existsByModule_IdModule(Long idModule);

    @Query("""
            SELECT n
            FROM Note n
            WHERE n.student.idUser = :studentId
              AND n.module.professeur.username = :professeurUsername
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