package com.devcamp.apionline_store.backend.security;

import com.devcamp.apionline_store.backend.entity.Permission;
import com.devcamp.apionline_store.backend.entity.Role;
import com.devcamp.apionline_store.backend.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final String fullName;
    private final boolean enabled;
    private final Set<GrantedAuthority> authorities;

    public UserPrincipal(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.fullName = user.getFullName();
        this.enabled = Boolean.TRUE.equals(user.getEnabled()) && !Boolean.TRUE.equals(user.getDeleted());

        Set<GrantedAuthority> granted = new LinkedHashSet<>();
        for (Role role : user.getRoles()) {
            granted.add(new SimpleGrantedAuthority("ROLE_" + role.getRoleKey()));
            for (Permission permission : role.getPermissions()) {
                granted.add(new SimpleGrantedAuthority(permission.getPermissionKey()));
            }
        }
        this.authorities = granted;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
