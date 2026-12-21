package com.wms.business.identity;

import com.wms.business.errors.ConflictException;
import com.wms.business.errors.NotFoundException;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWork;

public final class UserBusiness {
    private final IUserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public UserBusiness(IUserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    public ApplicationUser create(IUnitOfWork unitOfWork, String username, String email,
                                  String displayName, String password, SystemRole systemRole,
                                  boolean mustChangePassword, Long actorId) {
        String normalizedUsername = validateUsername(username);
        String normalizedEmail = validateEmail(email);
        String normalizedDisplayName = validateDisplayName(displayName);
        validatePassword(password);

        if (userRepository.findByUsername(unitOfWork, normalizedUsername).isPresent()) {
            throw new ConflictException("A user with this username already exists");
        }
        if (userRepository.findByEmail(unitOfWork, normalizedEmail).isPresent()) {
            throw new ConflictException("A user with this email already exists");
        }

        return userRepository.save(unitOfWork, new ApplicationUser(
            null, normalizedUsername, normalizedEmail, normalizedDisplayName,
            passwordHasher.hash(password), systemRole == null ? SystemRole.USER : systemRole,
            true, mustChangePassword, 0, null, null, actorId, actorId));
    }

    public void provisionAdministrator(IUnitOfWork unit,String username,String email,String password) {
        if(userRepository.count(unit)>0)return;
        create(unit,username,email,"Initial Administrator",password,SystemRole.SYSTEM_ADMIN,true,null);
    }

    public ApplicationUser update(IUnitOfWork unitOfWork, long id, long version, String username,
                                  String email, String displayName, SystemRole systemRole,
                                  boolean active, boolean mustChangePassword, Long actorId) {
        ApplicationUser user = userRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("User not found"));

        String normalizedUsername = validateUsername(username);
        String normalizedEmail = validateEmail(email);
        String normalizedDisplayName = validateDisplayName(displayName);

        userRepository.findByUsername(unitOfWork, normalizedUsername)
            .filter(existing -> !existing.id().equals(id))
            .ifPresent(existing -> { throw new ConflictException("A user with this username already exists"); });
        userRepository.findByEmail(unitOfWork, normalizedEmail)
            .filter(existing -> !existing.id().equals(id))
            .ifPresent(existing -> { throw new ConflictException("A user with this email already exists"); });

        SystemRole effectiveSystemRole = systemRole;
        boolean effectiveActive = active;
        boolean effectiveMustChangePassword = mustChangePassword;

        if (actorId != null && actorId.equals(id)) {
            effectiveSystemRole = user.systemRole();
            effectiveActive = user.active();
            effectiveMustChangePassword = user.mustChangePassword();
        }

        return userRepository.save(unitOfWork, new ApplicationUser(
            user.id(), normalizedUsername, normalizedEmail, normalizedDisplayName,
            user.passwordHash(), effectiveSystemRole, effectiveActive, effectiveMustChangePassword, version,
            user.createdAt(), user.updatedAt(), user.createdBy(), actorId));
    }

    public ApplicationUser changePassword(IUnitOfWork unitOfWork, long id, long version,
                                          String currentPassword, String newPassword, Long actorId) {
        ApplicationUser user = userRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("User not found"));

        if (!passwordHasher.matches(currentPassword, user.passwordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        validatePassword(newPassword);

        return userRepository.save(unitOfWork, new ApplicationUser(
            user.id(), user.username(), user.email(), user.displayName(),
            passwordHasher.hash(newPassword), user.systemRole(), user.active(), false, version,
            user.createdAt(), user.updatedAt(), user.createdBy(), actorId));
    }

    public ApplicationUser resetPassword(IUnitOfWork unitOfWork, long id, long version,
                                         String newPassword, boolean mustChangePassword, Long actorId) {
        ApplicationUser user = userRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("User not found"));
        validatePassword(newPassword);

        return userRepository.save(unitOfWork, new ApplicationUser(
            user.id(), user.username(), user.email(), user.displayName(),
            passwordHasher.hash(newPassword), user.systemRole(), user.active(), mustChangePassword, version,
            user.createdAt(), user.updatedAt(), user.createdBy(), actorId));
    }

    public ApplicationUser deactivate(IUnitOfWork unitOfWork, long id, long version, Long actorId) {
        ApplicationUser user = userRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("User not found"));

        return userRepository.save(unitOfWork, new ApplicationUser(
            user.id(), user.username(), user.email(), user.displayName(), user.passwordHash(),
            user.systemRole(), false, user.mustChangePassword(), version,
            user.createdAt(), user.updatedAt(), user.createdBy(), actorId));
    }

    public ApplicationUser find(IUnitOfWork unitOfWork, long id) {
        return userRepository.findById(unitOfWork, id)
            .orElseThrow(() -> new NotFoundException("User not found"));
    }

    public PageResult<ApplicationUser> search(IUnitOfWork unitOfWork, PageRequest request) {
        return userRepository.search(unitOfWork, request);
    }

    private String validateUsername(String username) {
        if (username == null) throw new IllegalArgumentException("Username is required");
        String normalized = username.trim().toLowerCase();
        if (!normalized.matches("[a-z0-9._-]{3,100}")) {
            throw new IllegalArgumentException("Username must contain 3 to 100 letters, digits, dots, underscores or hyphens");
        }
        return normalized;
    }

    private String validateEmail(String email) {
        if (email == null) throw new IllegalArgumentException("Email is required");
        String normalized = email.trim().toLowerCase();
        if (normalized.length() > 255 || !normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        return normalized;
    }

    private String validateDisplayName(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) throw new IllegalArgumentException("Display name is required");
        String normalized = displayName.trim();
        if (normalized.length() > 255) throw new IllegalArgumentException("Display name is too long");
        return normalized;
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 12 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must contain at least 12 characters and at most 72 UTF-8 bytes");
        }
    }
}
