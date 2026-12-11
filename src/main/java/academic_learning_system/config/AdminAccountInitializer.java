
package academic_learning_system.config;

import academic_learning_system.entity.User;
import academic_learning_system.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class AdminAccountInitializer {

    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Bean
    CommandLineRunner createAdmin(
            UserRepository userRepository) {

        return args -> {

            // Do not create an administrator without credentials
            if (adminEmail.isBlank() || adminPassword.isBlank()) {
                System.out.println(
                        "Admin account setup skipped: credentials not configured."
                );
                return;
            }

            // Do not overwrite an existing account
            if (userRepository.findByEmail(adminEmail).isPresent()) {
                System.out.println(
                        "Admin account already exists."
                );
                return;
            }

            User admin = new User();

            admin.setName("Administrator");
            admin.setEmail(adminEmail);
            admin.setPassword(
                    new BCryptPasswordEncoder().encode(adminPassword)
            );
            admin.setRole("ADMIN");

            userRepository.save(admin);

            System.out.println(
                    "Administrator account created successfully."
            );
        };
    }
}
