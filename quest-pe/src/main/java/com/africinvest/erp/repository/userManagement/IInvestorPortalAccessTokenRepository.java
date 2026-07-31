package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.InvestorPortalAccessToken;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IInvestorPortalAccessTokenRepository extends
    CrudRepository<InvestorPortalAccessToken, Long> {

  @Modifying
  @Query(value = "delete from InvestorPortalAccessToken where appUser.id = ?1")
  public void deleteByUserId(Long userId);

  @Modifying
  @Query(value = "delete from InvestorPortalAccessToken where user.id = ?1")
  public void deleteByInvPortalUserId(Long userId);

}
