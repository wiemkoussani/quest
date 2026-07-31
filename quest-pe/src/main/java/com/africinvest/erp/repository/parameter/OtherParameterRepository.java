package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.OtherParameter;
import com.africinvest.erp.enumerations.ParameterSectionEnum;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OtherParameterRepository extends CrudRepository<OtherParameter, Long> {

  public List<OtherParameter> findByActiveTrueAndSectionOrderBySortRankAsc(
      ParameterSectionEnum section);

  @Modifying
  @Query("update OtherParameter p set p.active=false where p.id in ?1")
  void deleteOtherParam(List<Long> ids);

}
