package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Delegation;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DelegationRepository extends CrudRepository<Delegation, Long> {

  @Modifying
  @Query("update Delegation d set d.active=false where d.id in ?1")
  void deleteDelegationsByIds(List<Long> ids);

}
