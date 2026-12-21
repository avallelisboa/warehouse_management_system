package com.wms.servicelayer.identity;


public interface IAuthenticationService {
    IdentityResponses.AuthenticationResponse current(long userId) throws Exception;
    record LoginIdentity(long id,String username,String passwordHash,boolean mustChangePassword,
                         java.util.List<String> authorities) {}
    LoginIdentity lookup(String username)throws Exception;
}
