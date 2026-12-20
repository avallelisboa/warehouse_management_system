package com.wms.servicelayer.identity;

import java.util.List;

public interface IMembershipService {
    IdentityResponses.MembershipResponse assign(MembershipCommands.Assign command, Long actorId) throws Exception;
    IdentityResponses.MembershipResponse update(long id, MembershipCommands.Update command, Long actorId) throws Exception;
    IdentityResponses.MembershipResponse find(long id) throws Exception;
    List<IdentityResponses.MembershipResponse> findByUser(long userId) throws Exception;
    List<IdentityResponses.MembershipResponse> findByCompany(long companyId) throws Exception;
}
