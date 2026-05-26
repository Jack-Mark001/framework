package com.example.framework.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 放入 Spring SecurityContext 的登录主体（由 JWT 解析得到）
 */
@Getter
public class JwtUserPrincipal implements UserDetails {

    private final Long userId;
    private final String username;
    private final String role;
    private final Collection<? extends GrantedAuthority> authorities;

    public JwtUserPrincipal(Long userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role != null ? role : "user";
        String ra = "ROLE_" + this.role.toUpperCase();
        this.authorities = List.of(new SimpleGrantedAuthority(ra));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return null;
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
        return true;
    }
}
