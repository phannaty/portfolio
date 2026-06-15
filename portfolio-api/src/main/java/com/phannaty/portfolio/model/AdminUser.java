package com.phannaty.portfolio.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Laravel equivalent: app/Models/User.php (the Authenticatable model)
 *
 * UserDetails is a Spring Security interface — implementing it tells Spring
 * "this is the class that represents an authenticated user."
 *
 * Required methods (like interface contracts in PHP):
 *   getUsername()       → user identifier (we use 'username')
 *   getPassword()       → BCrypt-hashed password
 *   getAuthorities()    → roles/permissions (like Laravel gates/roles)
 *   isAccountNonExpired, isAccountNonLocked, isCredentialsNonExpired, isEnabled
 *     → account status checks (we return true for all — keep it simple)
 */
@Entity
@Table(name = "admin_users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUser implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;   // stored as BCrypt hash

    // Returns the roles assigned to this user.
    // Laravel equivalent: $user->getRoleNames() or Gate::check('admin')
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    // The remaining methods are account-status checks.
    // Returning true = account is active and not locked.
    @Override public boolean isAccountNonExpired()     { return true; }
    @Override public boolean isAccountNonLocked()      { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled()               { return true; }
}
