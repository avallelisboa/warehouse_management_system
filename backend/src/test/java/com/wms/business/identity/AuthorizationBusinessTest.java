package com.wms.business.identity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import com.wms.business.errors.ForbiddenException;
import com.wms.business.repositories.ICompanyRepository;
import com.wms.business.repositories.IMembershipRepository;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWork;
import static com.wms.business.identity.AuthorizationBusiness.Permission.*;

class AuthorizationBusinessTest {
    private final IUserRepository users=mock(IUserRepository.class);
    private final ICompanyRepository companies=mock(ICompanyRepository.class);
    private final IMembershipRepository memberships=mock(IMembershipRepository.class);
    private final IUnitOfWork unit=mock(IUnitOfWork.class);
    private final AuthorizationBusiness business=new AuthorizationBusiness(users,memberships,companies);

    private void account(SystemRole role,boolean active) {
        when(users.findById(unit,1)).thenReturn(Optional.of(new ApplicationUser(1L,"operator","op@example.test",
            "Operator","unused",role,active,false,0,null,null,null,null)));
        when(companies.findById(unit,2)).thenReturn(Optional.of(new Company(2L,"ACME","Acme",true,0,null,null,null,null)));
    }

    private void membership(MembershipRole role,boolean active) {
        when(memberships.find(unit,1,2)).thenReturn(Optional.of(
            new CompanyMembership(1L,1L,2L,role,active,0,null,null,null,null)));
    }

    @Test void ownersAndAdministratorsCanManage() {
        account(SystemRole.USER,true);
        for(var role:new MembershipRole[]{MembershipRole.OWNER,MembershipRole.ADMIN}) {
            membership(role,true);
            assertDoesNotThrow(()->business.company(unit,1,2,MANAGE));
            assertDoesNotThrow(()->business.company(unit,1,2,OPERATE));
        }
    }
    @Test void membersCanOperateButCannotManageResources() {
        account(SystemRole.USER,true);
        membership(MembershipRole.MEMBER,true);
        assertDoesNotThrow(()->business.company(unit,1,2,OPERATE));
        assertThrows(ForbiddenException.class,()->business.company(unit,1,2,MANAGE));
    }
    @Test void viewersAreReadOnly() {
        account(SystemRole.USER,true);
        membership(MembershipRole.VIEWER,true);
        assertDoesNotThrow(()->business.company(unit,1,2,READ));
        assertThrows(ForbiddenException.class,()->business.company(unit,1,2,OPERATE));
    }
    @Test void inactiveMembershipAndDisabledAccountsAreRejected() {
        account(SystemRole.USER,true);
        membership(MembershipRole.OWNER,false);
        assertThrows(ForbiddenException.class,()->business.company(unit,1,2,READ));
        account(SystemRole.SYSTEM_ADMIN,false);
        assertThrows(ForbiddenException.class,()->business.company(unit,1,2,READ));
    }
    @Test void allCompanyReportingRequiresSystemAdministrator() {
        account(SystemRole.USER,true);
        membership(MembershipRole.OWNER,true);
        assertThrows(ForbiddenException.class,()->business.report(unit,1,null));
        account(SystemRole.SYSTEM_ADMIN,true);
        assertDoesNotThrow(()->business.report(unit,1,null));
    }
    @Test void inactiveCompanyCannotBeMutatedEvenBySystemAdministrator() {
        account(SystemRole.SYSTEM_ADMIN,true);
        when(companies.findById(unit,2)).thenReturn(Optional.of(new Company(2L,"ACME","Acme",false,0,null,null,null,null)));
        assertThrows(ForbiddenException.class,()->business.company(unit,1,2,OPERATE));
        assertDoesNotThrow(()->business.company(unit,1,2,READ));
    }
}
