package com.wms.api.identity;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.wms.configuration.IdentityPrincipal;
import com.wms.servicelayer.ServiceFactory;
import com.wms.servicelayer.identity.IMembershipService;
import com.wms.servicelayer.identity.MembershipCommands;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {
    private final IMembershipService membershipService;

    public MembershipController() {
        membershipService = ServiceFactory.getInstance().createMembershipService();
    }

    @PostMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public IdentityDtos.MembershipResponse assign(
        @Valid @RequestBody IdentityDtos.MembershipAssignRequest request,
        @AuthenticationPrincipal IdentityPrincipal actor
    ) throws Exception {
        return IdentityMappers.membership(membershipService.assign(
            new MembershipCommands.Assign(request.userId(), request.companyId(), request.role()), actor.getUserId()));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public IdentityDtos.MembershipResponse update(
        @PathVariable long id,
        @Valid @RequestBody IdentityDtos.MembershipUpdateRequest request,
        @AuthenticationPrincipal IdentityPrincipal actor
    ) throws Exception {
        return IdentityMappers.membership(membershipService.update(id,
            new MembershipCommands.Update(request.version(), request.role(), request.active()), actor.getUserId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public IdentityDtos.MembershipResponse find(@PathVariable long id) throws Exception {
        return IdentityMappers.membership(membershipService.find(id));
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or #userId == authentication.principal.userId")
    public List<IdentityDtos.MembershipResponse> findByUser(@PathVariable long userId) throws Exception {
        return membershipService.findByUser(userId).stream().map(IdentityMappers::membership).toList();
    }

    @GetMapping("/companies/{companyId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasAuthority('COMPANY_' + #companyId + '_OWNER') or hasAuthority('COMPANY_' + #companyId + '_ADMIN')")
    public List<IdentityDtos.MembershipResponse> findByCompany(@PathVariable long companyId) throws Exception {
        return membershipService.findByCompany(companyId).stream().map(IdentityMappers::membership).toList();
    }
}
