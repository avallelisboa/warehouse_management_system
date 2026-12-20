package com.wms.api.identity;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.wms.configuration.IdentityPrincipal;
import com.wms.servicelayer.ServiceFactory;
import com.wms.servicelayer.identity.IAuthenticationService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final IAuthenticationService authenticationService;

    public AuthController() {
        authenticationService = ServiceFactory.getInstance().createAuthenticationService();
    }

    @GetMapping("/csrf")
    public CsrfResponse csrf(CsrfToken csrfToken) {
        return new CsrfResponse(csrfToken.getHeaderName(), csrfToken.getToken());
    }

    @GetMapping("/me")
    public CurrentUserResponse me(@AuthenticationPrincipal IdentityPrincipal principal) throws Exception {
        var session = authenticationService.current(principal.getUserId());
        List<MembershipSummary> memberships = session.memberships().stream()
            .map(membership -> new MembershipSummary(
                membership.companyId(), membership.role(), membership.active()))
            .toList();

        return new CurrentUserResponse(
            session.id(), session.username(), session.email(), session.displayName(),
            session.systemRole(), session.mustChangePassword(), session.version(), memberships);
    }

    public record CsrfResponse(String headerName, String token) {}

    public record CurrentUserResponse(
        long id,
        String username,
        String email,
        String displayName,
        String systemRole,
        boolean mustChangePassword,
        long version,
        List<MembershipSummary> memberships
    ) {}

    public record MembershipSummary(
        long companyId,
        String role,
        boolean active
    ) {}
}
