package cp.campus.campustech.config;

import cp.campus.campustech.model.Role;
import cp.campus.campustech.model.User;
import cp.campus.campustech.repository.UserRepository;
import cp.campus.campustech.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates the first ADMIN on startup when the database has none.
 */
@Component
public class AdminInitializer implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminName;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
                            @Value("${app.admin.name}") String adminName,
                            @Value("${app.admin.email}") String adminEmail,
                            @Value("${app.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminName = adminName;
        this.adminEmail = UserService.normalizeEmail(adminEmail);
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        if (userRepository.existsByEmail(adminEmail)) {
            LOGGER.warn("No ADMIN exists and {} already belongs to another user: initial ADMIN not created.", adminEmail);
            return;
        }
        userRepository.save(new User(adminName, adminEmail, passwordEncoder.encode(adminPassword), Role.ADMIN));
        LOGGER.info("Initial ADMIN created: {}", adminEmail);
    }
}
