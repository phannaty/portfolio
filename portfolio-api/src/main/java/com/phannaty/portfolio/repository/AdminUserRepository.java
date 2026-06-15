package com.phannaty.portfolio.repository;

import com.phannaty.portfolio.model.AdminUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    // Spring Data generates: SELECT * FROM admin_users WHERE username = ?
    // Laravel equivalent: User::where('username', $username)->first()
    Optional<AdminUser> findByUsername(String username);
}
