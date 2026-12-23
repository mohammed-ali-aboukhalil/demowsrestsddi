package ma.estem.demowsrestsddi; // Package racine du projet

import lombok.NonNull; // Annotation Lombok indiquant que le paramètre ne peut pas être null
import ma.estem.demowsrestsddi.entities.Admin;
import ma.estem.demowsrestsddi.enums.Role;
import ma.estem.demowsrestsddi.repositories.AdminRepository;
import ma.estem.demowsrestsddi.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired; // Permet l'injection de dépendances par Spring
import org.springframework.boot.CommandLineRunner; // Interface permettant d'exécuter du code au démarrage
import org.springframework.boot.SpringApplication; // Classe qui lance l'application Spring Boot
import org.springframework.boot.autoconfigure.SpringBootApplication; // Active la configuration automatique de Spring Boot
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

@SpringBootApplication // Point d'entrée principal de l'application Spring Boot
@Slf4j
public class DemowsrestsddiApplication implements CommandLineRunner {

    @Autowired AdminRepository adminRepository; // Injecte le repository de l'administrateur
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap-admin.username:}")
    private String bootstrapAdminUsername;

    @Value("${app.bootstrap-admin.password:}")
    private String bootstrapAdminPassword;

    @Value("${app.bootstrap-admin.email:}")
    private String bootstrapAdminEmail;

    public static void main(String[] args) {
        SpringApplication.run(DemowsrestsddiApplication.class, args); // Démarre le serveur Tomcat et le contexte Spring
    }

    @Override // Méthode exécutée automatiquement juste après le démarrage de l'application
    public void run(String @NonNull ... args) throws Exception {

        // Provisionnement facultatif du premier compte administrateur via secrets de configuration.
        if (adminRepository.count() == 0) {
            boolean usernameConfigured = StringUtils.hasText(bootstrapAdminUsername);
            boolean passwordConfigured = StringUtils.hasText(bootstrapAdminPassword);
            boolean emailConfigured = StringUtils.hasText(bootstrapAdminEmail);

            if (usernameConfigured || passwordConfigured || emailConfigured) {
                if (!usernameConfigured || !passwordConfigured || !emailConfigured) {
                    throw new IllegalStateException(
                            "Pour provisionner le premier ADMIN, configurez "
                                    + "BOOTSTRAP_ADMIN_USERNAME, BOOTSTRAP_ADMIN_PASSWORD "
                                    + "et BOOTSTRAP_ADMIN_EMAIL."
                    );
                }
                if (userRepository.existsByUsername(bootstrapAdminUsername)
                        || userRepository.existsByEmail(bootstrapAdminEmail)) {
                    throw new IllegalStateException(
                            "Le username ou l'e-mail du premier ADMIN est déjà utilisé."
                    );
                }

                Admin admin = new Admin();
                admin.setUsername(bootstrapAdminUsername);
                admin.setPassword(passwordEncoder.encode(bootstrapAdminPassword));
                admin.setNom("Administrateur");
                admin.setPrenom("Initial");
                admin.setEmail(bootstrapAdminEmail);
                admin.setRole(Role.ADMIN);
                adminRepository.save(admin);
                log.info("Initial ADMIN account provisioned from configured bootstrap credentials.");
            } else {
                log.warn(
                        "No ADMIN account exists and bootstrap credentials are not configured; "
                                + "no administrator was created."
                );
            }
        }

    }
}