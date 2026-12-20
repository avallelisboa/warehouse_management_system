package com.wms.business.identity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import com.wms.business.errors.ConflictException;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWork;

class UserBusinessTest {
    @Test
    void rejectsDuplicateUsername() {
        IUserRepository repository = mock(IUserRepository.class);
        PasswordHasher passwordHasher = mock(PasswordHasher.class);
        IUnitOfWork unitOfWork = mock(IUnitOfWork.class);

        when(repository.findByUsername(unitOfWork, "existing"))
            .thenReturn(Optional.of(new ApplicationUser(1L, "existing", "existing@example.com", "Existing",
                "hash", SystemRole.USER, true, false, 0, null, null, null, null)));

        UserBusiness business = new UserBusiness(repository, passwordHasher);

        assertThrows(ConflictException.class,
            () -> business.create(unitOfWork, "existing", "new@example.com", "New User",
                "StrongPassword!1", SystemRole.USER, false, 1L));
    }

    @Test
    void hashesPasswordWhenCreatingUser() {
        IUserRepository repository = mock(IUserRepository.class);
        PasswordHasher passwordHasher = mock(PasswordHasher.class);
        IUnitOfWork unitOfWork = mock(IUnitOfWork.class);

        when(repository.findByUsername(unitOfWork, "newuser")).thenReturn(Optional.empty());
        when(repository.findByEmail(unitOfWork, "new@example.com")).thenReturn(Optional.empty());
        when(passwordHasher.hash("StrongPassword!1")).thenReturn("encoded-password");
        when(repository.save(eq(unitOfWork), any(ApplicationUser.class)))
            .thenAnswer(invocation -> invocation.getArgument(1));

        UserBusiness business = new UserBusiness(repository, passwordHasher);
        ApplicationUser user = business.create(unitOfWork, "newuser", "new@example.com", "New User",
            "StrongPassword!1", SystemRole.USER, true, 1L);

        assertEquals("encoded-password", user.passwordHash());
        verify(passwordHasher).hash("StrongPassword!1");
    }

    @Test
    void rejectsWeakPassword() {
        IUserRepository repository = mock(IUserRepository.class);
        PasswordHasher passwordHasher = mock(PasswordHasher.class);
        IUnitOfWork unitOfWork = mock(IUnitOfWork.class);

        UserBusiness business = new UserBusiness(repository, passwordHasher);

        assertThrows(IllegalArgumentException.class,
            () -> business.create(unitOfWork, "newuser", "new@example.com", "New User",
                "short", SystemRole.USER, false, 1L));
    }

    @Test
    void selfUpdateCannotElevateSystemRoleOrChangeActiveState() {
        IUserRepository repository = mock(IUserRepository.class);
        PasswordHasher passwordHasher = mock(PasswordHasher.class);
        IUnitOfWork unitOfWork = mock(IUnitOfWork.class);
        ApplicationUser existing = new ApplicationUser(1L, "existing", "existing@example.com", "Existing",
            "hash", SystemRole.USER, true, false, 3, null, null, null, null);

        when(repository.findById(unitOfWork, 1L)).thenReturn(Optional.of(existing));
        when(repository.findByUsername(unitOfWork, "existing")).thenReturn(Optional.of(existing));
        when(repository.findByEmail(unitOfWork, "existing@example.com")).thenReturn(Optional.of(existing));
        when(repository.save(eq(unitOfWork), any(ApplicationUser.class)))
            .thenAnswer(invocation -> invocation.getArgument(1));

        UserBusiness business = new UserBusiness(repository, passwordHasher);
        ApplicationUser updated = business.update(unitOfWork, 1L, 3, "existing", "existing@example.com",
            "Updated Name", SystemRole.SYSTEM_ADMIN, false, true, 1L);

        assertEquals(SystemRole.USER, updated.systemRole());
        assertEquals(true, updated.active());
        assertEquals(false, updated.mustChangePassword());
    }
}
