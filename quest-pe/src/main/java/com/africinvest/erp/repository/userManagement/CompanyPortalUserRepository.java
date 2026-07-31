package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface CompanyPortalUserRepository extends CrudRepository<CompanyPortalUser, Long>,
    RevisionRepository<CompanyPortalUser, Long, Integer> {

  @Query("select distinct user from CompanyPortalUser as user where user.disabled=false")
  List<CompanyPortalUser> findCompanyPortalUsers();

  @Query("select count(*) from CompanyPortalUser as user where user.email = ?1")
  Long checkMailExistance(String mail);

  @Query("SELECT DISTINCT u FROM CompanyPortalUser u " +
      "LEFT JOIN FETCH u.roles r " +
      "LEFT JOIN FETCH r.operations " +
      "WHERE u.login = :login")
  CompanyPortalUser findByLoginWithRolesAndOperations(@Param("login") String login);

  @Query("SELECT DISTINCT u FROM CompanyPortalUser u " +
      "LEFT JOIN FETCH u.roles " +
      "WHERE u.login = :login")
  CompanyPortalUser findByLoginWithRoles(@Param("login") String login);

  CompanyPortalUser findByLogin(String username);

  List<CompanyPortalUser> findAllByCompanyId(Long companyId);

  CompanyPortalUser findByEmailAndDisabledFalse(String mail);

  int countByLogin(String username);

}
