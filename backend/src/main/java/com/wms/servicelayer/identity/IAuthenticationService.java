package com.wms.servicelayer.identity;


public interface IAuthenticationService {
    IdentityResponses.AuthenticationResponse current(long userId) throws Exception;
}
