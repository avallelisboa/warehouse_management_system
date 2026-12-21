package com.wms.servicelayer.identity;


public interface IUserService {
    void provisionAdministrator(String username,String email,String password)throws Exception;
    IdentityResponses.UserResponse create(UserCommands.Create command, Long actorId) throws Exception;
    IdentityResponses.UserResponse update(long id, UserCommands.Update command, Long actorId) throws Exception;
    IdentityResponses.UserResponse deactivate(long id, UserCommands.Deactivate command, Long actorId) throws Exception;
    IdentityResponses.UserResponse changePassword(long id, UserCommands.ChangePassword command, Long actorId) throws Exception;
    IdentityResponses.UserResponse resetPassword(long id, UserCommands.ResetPassword command, Long actorId) throws Exception;
    IdentityResponses.UserResponse find(long id) throws Exception;
    IdentityResponses.PageResponse<IdentityResponses.UserResponse> search(IdentityResponses.PageRequest request) throws Exception;
}
