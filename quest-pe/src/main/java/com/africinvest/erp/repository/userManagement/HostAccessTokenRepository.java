package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.HostAccessToken;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HostAccessTokenRepository extends CrudRepository<HostAccessToken, Long> {

  public void deleteByUser(AIUser user);
}
