package com.phannaty.portfolio.config;

import com.phannaty.portfolio.model.AdminUser;
import com.phannaty.portfolio.repository.AdminUserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "admin.seed-password=test-only-password",
        "spring.datasource.url=jdbc:h2:mem:seedertest;DB_CLOSE_DELAY=-1;MODE=MySQL"
})
@DisplayName("Data Seeder")
class DataSeederTest {

    @Autowired private DataSeeder seeder;
    @Autowired private AdminUserRepository users;
    @Autowired private PasswordEncoder encoder;

    @Test
    @DisplayName("An old admin password is replaced by ADMIN_PASSWORD on restart")
    void run_withChangedPassword_updatesExistingAdmin() {
        AdminUser admin = users.findByUsername("admin").orElseThrow();
        admin.setPassword(encoder.encode("old-password"));
        users.save(admin);

        seeder.run(null);

        String hash = users.findByUsername("admin").orElseThrow().getPassword();
        assertTrue(encoder.matches("test-only-password", hash));
        assertFalse(encoder.matches("old-password", hash));
    }
}
