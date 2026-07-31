package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.AccountAccessToken;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountAccessTokenRepository extends CrudRepository<AccountAccessToken, Long> {

  public Long countByUniqueUrl(String url);

  public AccountAccessToken findByUniqueUrl(String uniqueUrl);

  public void deleteByUser(AIUser user);
}
