package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InvestorPortalUserRepository extends CrudRepository<InvestorPortalUser, Long>,
    RevisionRepository<InvestorPortalUser, Long, Integer>,
    JpaSpecificationExecutor<InvestorPortalUser> {

  @Query("select distinct user from InvestorPortalUser as user where user.disabled=false")
  List<InvestorPortalUser> findInvestorPortalUsers();

  int countByLogin(String username);

  @Query("SELECT DISTINCT u FROM InvestorPortalUser u " +
      "LEFT JOIN FETCH u.roles r " +
      "LEFT JOIN FETCH r.operations " +
      "WHERE u.login = :login")
  InvestorPortalUser findByLoginWithRolesAndOperations(@Param("login") String login);

  @Query("SELECT DISTINCT u FROM InvestorPortalUser u " +
      "LEFT JOIN FETCH u.roles " +
      "WHERE u.login = :login")
  InvestorPortalUser findByLoginWithRoles(@Param("login") String login);

  InvestorPortalUser findByLogin(String username);

  InvestorPortalUser findByEmailAndDisabledFalse(String mail);

  @Query("select count(*) from InvestorPortalUser as user where email = ?1")
  Long findMailExistance(String mail);

  int countByEmail(String email);

  List<InvestorPortalUser> findAll();


  @NativeQuery("select distinct * from investor_portal_user join IPUSER_INVESTORS on IPUSER_INVESTORS.IPUSER_ID = investor_portal_user.id where IPUSER_INVESTORS.INVESTOR_ID = ?1")
  Set<InvestorPortalUser> findAllByInvestor_id(Long investorsId);

}
