package com.wms.configuration;

import java.util.stream.Collectors;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.wms.servicelayer.ServiceFactory;
import com.wms.servicelayer.identity.IAuthenticationService;

public final class ApplicationUserDetailsService implements UserDetailsService {
    private final IAuthenticationService service=ServiceFactory.getInstance().createAuthenticationService();

    @Override
    public UserDetails loadUserByUsername(String username) {
        try {
            var identity=service.lookup(username);
            return new IdentityPrincipal(identity.id(),identity.username(),identity.passwordHash(),true,
                identity.authorities().stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet()),
                identity.mustChangePassword());
        } catch(Exception exception) {
            throw new UsernameNotFoundException("Authentication lookup failed",exception);
        }
    }
}
