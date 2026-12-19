package ma.estem.demowsrestsddi.repositories;

import ma.estem.demowsrestsddi.entities.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {
    Admin findByUsernameAndPassword(String username, String password);
}