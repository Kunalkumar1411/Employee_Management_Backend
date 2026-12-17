package com.example.employeemanagement.security;

import com.example.employeemanagement.entity.AccountRole;
import com.example.employeemanagement.entity.UserAccount;
import com.example.employeemanagement.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public BootstrapAdminInitializer(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder,
                                     @Value("${app.security.bootstrap-admin.username:}") String username,
                                     @Value("${app.security.bootstrap-admin.password:}") String password) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (username.isBlank() && password.isBlank()) {
            return;
        }
        if (username.isBlank() || password.isBlank()) {
            throw new IllegalStateException("Set both ADMIN_USERNAME and ADMIN_PASSWORD to bootstrap an administrator");
        }
        if (username.length() < 3 || username.length() > 50 || !username.matches("[A-Za-z0-9._-]+")) {
            throw new IllegalStateException("ADMIN_USERNAME must be 3-50 letters, numbers, dots, underscores, or hyphens");
        }
        if (password.length() < 12 || password.length() > 72) {
            throw new IllegalStateException("ADMIN_PASSWORD must contain 12-72 characters");
        }

        String normalizedUsername = username.toLowerCase(Locale.ROOT);
        userAccountRepository.findByUsernameIgnoreCase(normalizedUsername).ifPresentOrElse(account -> {
            if (account.getRole() != AccountRole.ADMIN) {
                throw new IllegalStateException("The configured bootstrap administrator username belongs to a USER account");
            }
        }, () -> userAccountRepository.save(new UserAccount(normalizedUsername,
                passwordEncoder.encode(password), AccountRole.ADMIN)));
    }
}