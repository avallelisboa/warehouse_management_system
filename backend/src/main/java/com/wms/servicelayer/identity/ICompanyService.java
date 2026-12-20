package com.wms.servicelayer.identity;


public interface ICompanyService {
    IdentityResponses.CompanyResponse create(CompanyCommands.Create command, Long actorId) throws Exception;
    IdentityResponses.CompanyResponse update(long id, CompanyCommands.Update command, Long actorId) throws Exception;
    IdentityResponses.CompanyResponse deactivate(long id, CompanyCommands.Deactivate command, Long actorId) throws Exception;
    IdentityResponses.CompanyResponse find(long id) throws Exception;
    IdentityResponses.PageResponse<IdentityResponses.CompanyResponse> search(CompanyCommands.Search command) throws Exception;
}
