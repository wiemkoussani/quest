package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Governorate;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface IGovernorateRepository extends CrudRepository<Governorate, Long> {
  @Modifying
  @Query("update Governorate g set g.active=false where g.id in ?1")
  void deleteGovernoratesByIds(List<Long> ids);
}
