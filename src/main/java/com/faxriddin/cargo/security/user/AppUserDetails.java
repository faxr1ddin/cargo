package com.faxriddin.cargo.security.user;

import com.faxriddin.cargo.user.entity.Role;
import com.faxriddin.cargo.user.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class AppUserDetails implements UserDetails {

    private final Long id;
    private final String username;
    private final String passwordHash;
    private final Role role;
    private final boolean blocked;

    public AppUserDetails(Long id, String username, String passwordHash, Role role, boolean blocked) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.blocked = blocked;
    }

    public static AppUserDetails from(User user) {
        return new AppUserDetails(user.getId(), user.getUsername(), user.getPassword(), user.getRole(), user.isBlocked());
    }

    public Long getId() {
        return id;
    }

    public Role getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !blocked;
    }
}
