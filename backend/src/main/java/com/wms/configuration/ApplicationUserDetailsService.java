package com.wms.configuration;

import java.util.HashSet;
import java.util.Set;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.wms.business.identity.ApplicationUser;
import com.wms.business.identity.CompanyMembership;
import com.wms.business.identity.SystemRole;
import com.wms.business.repositories.IMembershipRepository;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWorkExecutor;
import com.wms.dataaccess.DataAccessFactory;

public final class ApplicationUserDetailsService implements UserDetailsService {
    private final IUnitOfWorkExecutor unitOfWorkExecutor;
    private final IUserRepository userRepository;
    private final IMembershipRepository membershipRepository;

    public ApplicationUserDetailsService() {
        DataAccessFactory factory = DataAccessFactory.getInstance();
        this.unitOfWorkExecutor = factory.createUnitOfWorkExecutor();
        this.userRepository = factory.createUserRepository();
        this.membershipRepository = factory.createMembershipRepository();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            ApplicationUser user = unitOfWorkExecutor.execute(unitOfWork ->
                userRepository.findByUsername(unitOfWork, username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found")));

            Set<GrantedAuthority> authorities = new HashSet<>();
            if (user.systemRole() == SystemRole.SYSTEM_ADMIN) {
                authorities.add(new SimpleGrantedAuthority("ROLE_SYSTEM_ADMIN"));
            } else {
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
            }

            unitOfWorkExecutor.execute(unitOfWork -> {
                for (CompanyMembership membership : membershipRepository.findByUser(unitOfWork, user.id())) {
                    authorities.add(new SimpleGrantedAuthority(
                        "COMPANY_" + membership.companyId() + "_" + membership.role().name()));
                }
                return null;
            });

            return new IdentityPrincipal(
                user.id(), user.username(), user.passwordHash(), user.active(), authorities);
        } catch (UsernameNotFoundException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new UsernameNotFoundException("Authentication lookup failed", exception);
        }
    }
}
