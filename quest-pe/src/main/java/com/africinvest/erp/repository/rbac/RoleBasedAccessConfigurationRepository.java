package com.africinvest.erp.repository.rbac;

import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface RoleBasedAccessConfigurationRepository extends
        GenericDeleteRepository<RoleBasedAccessConfiguration, Long>,
        RevisionRepository<RoleBasedAccessConfiguration, Long, Integer> {

    @Modifying
    @Query("update RoleBasedAccessConfiguration c set c.relatedConfiguration=null where c.relatedConfiguration.id = ?1")
    void deleteByConfiguration(Long id);

    @Modifying
    @NativeQuery("delete from ACCESS_CONFIGURATION_ROLES where CONFIG_ID = ?1")
    public void deleteOperationConfigurationRoles(Long configId);

    @Modifying
    @NativeQuery("delete from ACCESS_CONFIGURATION_ROLES where ROLE_ID = ?1")
    public void deleteRoleFromOperationConfiguration(Long roleId);

    @Modifying
    @NativeQuery("delete from ACCESS_CONFIGURATION_WHITE_LIST_USERS where CONFIG_ID = ?1")
    public void deleteOperationConfigurationWhiteListUsers(Long configId);

    @Modifying
    @NativeQuery("delete from ACCESS_CONFIGURATION_BLACK_LIST_USERS where CONFIG_ID=?1")
    public void deleteOperationConfigurationBlackListUsers(Long configId);

    public List<RoleBasedAccessConfiguration> findByWhiteListUsersContainsOrBlackListUsersContains(
            AIUser user, AIUser user2);
}
