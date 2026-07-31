package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.FundStatusParameter;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface FundStatusParameterRepository extends CrudRepository<FundStatusParameter, Long>,
    RevisionRepository<FundStatusParameter, Long, Integer> {

  List<FundStatusParameter> findAll();

  FundStatusParameter findByValue(String value);

  List<FundStatusParameter> findListByValue(String value);

  @Modifying
  @Query("update FundStatusParameter p set p.active=false where p.id in ?1")
  void deleteFundStatus(List<Long> ids);

}
