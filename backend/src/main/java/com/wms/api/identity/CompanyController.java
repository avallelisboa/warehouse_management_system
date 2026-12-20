package com.wms.api.identity;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.wms.servicelayer.identity.IdentityResponses;
import com.wms.configuration.IdentityPrincipal;
import com.wms.servicelayer.ServiceFactory;
import com.wms.servicelayer.identity.CompanyCommands;
import com.wms.servicelayer.identity.ICompanyService;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {
    private final ICompanyService companyService;

    public CompanyController() {
        companyService = ServiceFactory.getInstance().createCompanyService();
    }

    @PostMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public IdentityDtos.CompanyResponse create(
        @Valid @RequestBody IdentityDtos.CompanyCreateRequest request,
        @AuthenticationPrincipal IdentityPrincipal actor
    ) throws Exception {
        return IdentityMappers.company(companyService.create(
            new CompanyCommands.Create(request.code(), request.name()), actor.getUserId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasAuthority('COMPANY_' + #id + '_OWNER') or hasAuthority('COMPANY_' + #id + '_ADMIN')")
    public IdentityDtos.CompanyResponse update(
        @PathVariable long id,
        @Valid @RequestBody IdentityDtos.CompanyUpdateRequest request,
        @AuthenticationPrincipal IdentityPrincipal actor
    ) throws Exception {
        return IdentityMappers.company(companyService.update(id,
            new CompanyCommands.Update(request.version(), request.code(), request.name(), request.active()), actor.getUserId()));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasAuthority('COMPANY_' + #id + '_OWNER')")
    public IdentityDtos.CompanyResponse deactivate(
        @PathVariable long id,
        @Valid @RequestBody IdentityDtos.CompanyDeactivateRequest request,
        @AuthenticationPrincipal IdentityPrincipal actor
    ) throws Exception {
        return IdentityMappers.company(companyService.deactivate(id,
            new CompanyCommands.Deactivate(request.version()), actor.getUserId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasAuthority('COMPANY_' + #id + '_OWNER') or hasAuthority('COMPANY_' + #id + '_ADMIN') or hasAuthority('COMPANY_' + #id + '_MEMBER') or hasAuthority('COMPANY_' + #id + '_VIEWER')")
    public IdentityDtos.CompanyResponse find(@PathVariable long id) throws Exception {
        return IdentityMappers.company(companyService.find(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public IdentityResponses.PageResponse<IdentityDtos.CompanyResponse> search(
        @RequestParam(defaultValue="0") int page,
        @RequestParam(defaultValue="20") int size,
        @RequestParam(defaultValue="name") String sortBy,
        @RequestParam(defaultValue="asc") String sortDirection,
        @RequestParam(required=false) String search
    ) throws Exception {
        var result = companyService.search(new CompanyCommands.Search(
            page, size, sortBy, sortDirection, search));
        return new IdentityResponses.PageResponse<>(result.content().stream().map(IdentityMappers::company).toList(),
            result.totalElements(), result.page(), result.size());
    }
}
