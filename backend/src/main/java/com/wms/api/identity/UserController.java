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
import com.wms.servicelayer.identity.IUserService;
import com.wms.servicelayer.identity.UserCommands;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final IUserService userService;

    public UserController() {
        userService = ServiceFactory.getInstance().createUserService();
    }

    @PostMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public IdentityDtos.UserResponse create(
        @Valid @RequestBody IdentityDtos.UserCreateRequest request,
        @AuthenticationPrincipal IdentityPrincipal actor
    ) throws Exception {
        return IdentityMappers.user(userService.create(new UserCommands.Create(
            request.username(), request.email(), request.displayName(), request.password(),
            request.systemRole(), request.mustChangePassword()), actor.getUserId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or #id == authentication.principal.userId")
    public IdentityDtos.UserResponse update(
        @PathVariable long id,
        @Valid @RequestBody IdentityDtos.UserUpdateRequest request,
        @AuthenticationPrincipal IdentityPrincipal actor
    ) throws Exception {
        return IdentityMappers.user(userService.update(id, new UserCommands.Update(
            request.version(), request.username(), request.email(), request.displayName(),
            request.systemRole(), request.active(), request.mustChangePassword()), actor.getUserId()));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public IdentityDtos.UserResponse deactivate(
        @PathVariable long id,
        @Valid @RequestBody IdentityDtos.UserDeactivateRequest request,
        @AuthenticationPrincipal IdentityPrincipal actor
    ) throws Exception {
        return IdentityMappers.user(userService.deactivate(id,
            new UserCommands.Deactivate(request.version()), actor.getUserId()));
    }

    @PatchMapping("/{id}/password/reset")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public IdentityDtos.UserResponse resetPassword(
        @PathVariable long id,
        @Valid @RequestBody IdentityDtos.ResetPasswordRequest request,
        @AuthenticationPrincipal IdentityPrincipal actor
    ) throws Exception {
        return IdentityMappers.user(userService.resetPassword(id,
            new UserCommands.ResetPassword(request.version(), request.newPassword(), request.mustChangePassword()), actor.getUserId()));
    }

    @PatchMapping("/{id}/password/change")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or #id == authentication.principal.userId")
    public IdentityDtos.UserResponse changePassword(
        @PathVariable long id,
        @Valid @RequestBody IdentityDtos.ChangePasswordRequest request,
        @AuthenticationPrincipal IdentityPrincipal actor
    ) throws Exception {
        return IdentityMappers.user(userService.changePassword(id,
            new UserCommands.ChangePassword(request.version(), request.currentPassword(), request.newPassword()), actor.getUserId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or #id == authentication.principal.userId")
    public IdentityDtos.UserResponse find(@PathVariable long id) throws Exception {
        return IdentityMappers.user(userService.find(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public IdentityResponses.PageResponse<IdentityDtos.UserResponse> search(
        @RequestParam(defaultValue="0") int page,
        @RequestParam(defaultValue="20") int size,
        @RequestParam(defaultValue="username") String sortBy,
        @RequestParam(defaultValue="asc") String sortDirection,
        @RequestParam(required=false) String search
    ) throws Exception {
        var result = userService.search(new IdentityResponses.PageRequest(
            page, size, sortBy, sortDirection, search));
        return new IdentityResponses.PageResponse<>(result.content().stream().map(IdentityMappers::user).toList(),
            result.totalElements(), result.page(), result.size());
    }
}
