package ru.servicemonitor.config;

import ru.servicemonitor.entity.AppUser;
import ru.servicemonitor.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner createUsers(
            AppUserRepository repository,
            PasswordEncoder encoder,
            @Value("${app.security.admin-password:admin123}") String adminPassword,
            @Value("${app.security.user-password:user123}") String userPassword) {

        return args -> {

            if (repository.findByUsername("admin").isEmpty()) {

                AppUser admin = new AppUser();

                admin.setUsername("admin");
                admin.setPasswordHash(
                        encoder.encode(adminPassword)
                );
                admin.setRole("ADMIN");

                repository.save(admin);
            }

            if (repository.findByUsername("user").isEmpty()) {

                AppUser user = new AppUser();

                user.setUsername("user");
                user.setPasswordHash(
                        encoder.encode(userPassword)
                );
                user.setRole("USER");

                repository.save(user);
            }
        };
    }
}
