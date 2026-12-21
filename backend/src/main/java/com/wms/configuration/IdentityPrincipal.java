package com.wms.configuration;

import java.util.Collection;
import java.util.Set;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public final class IdentityPrincipal implements UserDetails {
    private final long userId;
    private final String username;
    private final String password;
    private final boolean active;
    private final Set<GrantedAuthority> authorities;
    private final boolean mustChangePassword;

    public IdentityPrincipal(long userId, String username, String password,
                             boolean active, Set<GrantedAuthority> authorities) {
        this(userId,username,password,active,authorities,false);
    }

    public IdentityPrincipal(long userId,String username,String password,boolean active,
                             Set<GrantedAuthority> authorities,boolean mustChangePassword) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.active = active;
        this.authorities = authorities;
        this.mustChangePassword=mustChangePassword;
    }

    public boolean mustChangePassword(){return mustChangePassword;}

    public long getUserId() {
        return userId;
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
        return active;
    }

    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return active;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
