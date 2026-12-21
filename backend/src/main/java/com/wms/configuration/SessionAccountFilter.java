package com.wms.configuration;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

/** Refreshes account permissions for each HTTP request; contains no company selection state. */
public final class SessionAccountFilter extends OncePerRequestFilter {
    private final ApplicationUserDetailsService users;

    public SessionAccountFilter(ApplicationUserDetailsService users){this.users=users;}

    @Override
    protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)
        throws ServletException,IOException {
        var authentication=SecurityContextHolder.getContext().getAuthentication();
        if(authentication!=null && authentication.getPrincipal() instanceof IdentityPrincipal previous) {
            try {
                var current=(IdentityPrincipal)users.loadUserByUsername(previous.getUsername());
                if(current.getUserId()!=previous.getUserId())throw new UsernameNotFoundException("Account changed");
                var refreshed=UsernamePasswordAuthenticationToken.authenticated(current,null,current.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(refreshed);
                String path=request.getServletPath();
                boolean passwordRoute=path.equals("/api/users/"+current.getUserId()+"/password/change");
                if(current.mustChangePassword() && !path.startsWith("/api/auth/") && !passwordRoute) {
                    response.setStatus(403);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Change your password before continuing\"}");
                    return;
                }
            } catch(UsernameNotFoundException exception) {
                SecurityContextHolder.clearContext();
                if(request.getSession(false)!=null)request.getSession(false).invalidate();
                response.sendError(401);
                return;
            }
        }
        chain.doFilter(request,response);
    }
}
