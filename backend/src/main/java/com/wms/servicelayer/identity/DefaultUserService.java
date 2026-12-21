package com.wms.servicelayer.identity;

import com.wms.business.identity.UserBusiness;
import com.wms.business.transactions.IUnitOfWorkExecutor;

public final class DefaultUserService implements IUserService {
    @Override public void provisionAdministrator(String username,String email,String password)throws Exception {
        unitOfWorkExecutor.execute(unit->{userBusiness.provisionAdministrator(unit,username,email,password);return null;});
    }
    private final UserBusiness userBusiness;
    private final IUnitOfWorkExecutor unitOfWorkExecutor;

    public DefaultUserService(UserBusiness userBusiness, IUnitOfWorkExecutor unitOfWorkExecutor) {
        this.userBusiness = userBusiness;
        this.unitOfWorkExecutor = unitOfWorkExecutor;
    }

    @Override
    public IdentityResponses.UserResponse create(UserCommands.Create command, Long actorId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(userBusiness.create(
            unitOfWork, command.username(), command.email(), command.displayName(), command.password(),
            com.wms.business.identity.SystemRole.valueOf(command.systemRole().toUpperCase()), command.mustChangePassword(), actorId)));
    }

    @Override
    public IdentityResponses.UserResponse update(long id, UserCommands.Update command, Long actorId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(userBusiness.update(
            unitOfWork, id, command.version(), command.username(), command.email(), command.displayName(),
            com.wms.business.identity.SystemRole.valueOf(command.systemRole().toUpperCase()), command.active(), command.mustChangePassword(), actorId)));
    }

    @Override
    public IdentityResponses.UserResponse deactivate(long id, UserCommands.Deactivate command, Long actorId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(userBusiness.deactivate(
            unitOfWork, id, command.version(), actorId)));
    }

    @Override
    public IdentityResponses.UserResponse changePassword(long id, UserCommands.ChangePassword command, Long actorId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(userBusiness.changePassword(
            unitOfWork, id, command.version(), command.currentPassword(), command.newPassword(), actorId)));
    }

    @Override
    public IdentityResponses.UserResponse resetPassword(long id, UserCommands.ResetPassword command, Long actorId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(userBusiness.resetPassword(
            unitOfWork, id, command.version(), command.newPassword(), command.mustChangePassword(), actorId)));
    }

    @Override
    public IdentityResponses.UserResponse find(long id) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(userBusiness.find(unitOfWork, id)));
    }

    @Override
    public IdentityResponses.PageResponse<IdentityResponses.UserResponse> search(IdentityResponses.PageRequest request) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> {
            var result = userBusiness.search(unitOfWork,
                new com.wms.business.identity.PageRequest(
                    request.page(), request.size(), request.sortBy(), request.sortDirection(), request.search()));
            return new IdentityResponses.PageResponse<>(
                result.content().stream().map(this::map).toList(),
                result.totalElements(), result.page(), result.size());
        });
    }

    private IdentityResponses.UserResponse map(com.wms.business.identity.ApplicationUser user) {
        return new IdentityResponses.UserResponse(user.id(), user.username(), user.email(), user.displayName(),
            user.systemRole().name(), user.active(), user.mustChangePassword(), user.version(),
            user.createdAt(), user.updatedAt());
    }
}
