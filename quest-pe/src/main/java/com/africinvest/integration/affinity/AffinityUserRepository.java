package com.africinvest.integration.affinity;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface AffinityUserRepository extends CrudRepository<AffinityUser, Long> {

  List<AffinityUser> findAllByEnabledIsTrue();

  List<AffinityUser> findByUser(AIUser user);
}
