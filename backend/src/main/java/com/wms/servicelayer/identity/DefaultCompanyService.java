package com.wms.servicelayer.identity;

import com.wms.business.identity.CompanyBusiness;
import com.wms.business.transactions.IUnitOfWorkExecutor;

public final class DefaultCompanyService implements ICompanyService {
    private final CompanyBusiness companyBusiness;
    private final IUnitOfWorkExecutor unitOfWorkExecutor;

    public DefaultCompanyService(CompanyBusiness companyBusiness, IUnitOfWorkExecutor unitOfWorkExecutor) {
        this.companyBusiness = companyBusiness;
        this.unitOfWorkExecutor = unitOfWorkExecutor;
    }

    @Override
    public IdentityResponses.CompanyResponse create(CompanyCommands.Create command, Long actorId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork ->
            map(companyBusiness.create(unitOfWork, command.code(), command.name(), actorId)));
    }

    @Override
    public IdentityResponses.CompanyResponse update(long id, CompanyCommands.Update command, Long actorId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(companyBusiness.update(
            unitOfWork, id, command.version(), command.code(), command.name(), command.active(), actorId)));
    }

    @Override
    public IdentityResponses.CompanyResponse deactivate(long id, CompanyCommands.Deactivate command, Long actorId) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(companyBusiness.deactivate(
            unitOfWork, id, command.version(), actorId)));
    }

    @Override
    public IdentityResponses.CompanyResponse find(long id) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> map(companyBusiness.find(unitOfWork, id)));
    }

    @Override
    public IdentityResponses.PageResponse<IdentityResponses.CompanyResponse> search(CompanyCommands.Search command) throws Exception {
        return unitOfWorkExecutor.execute(unitOfWork -> {
            var result = companyBusiness.search(unitOfWork,
                new com.wms.business.identity.PageRequest(
                    command.page(), command.size(), command.sortBy(), command.sortDirection(), command.search()));
            return new IdentityResponses.PageResponse<>(
                result.content().stream().map(this::map).toList(),
                result.totalElements(), result.page(), result.size());
        });
    }

    private IdentityResponses.CompanyResponse map(com.wms.business.identity.Company company) {
        return new IdentityResponses.CompanyResponse(company.id(), company.code(), company.name(), company.active(),
            company.version(), company.createdAt(), company.updatedAt());
    }
}
