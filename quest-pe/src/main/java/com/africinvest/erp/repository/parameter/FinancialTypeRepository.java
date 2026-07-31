package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.FinancialType;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface FinancialTypeRepository extends CrudRepository<FinancialType, Long>,
    RevisionRepository<FinancialType, Long, Integer> {

  @Modifying
  @Query("update FinancialType p set p.active=false where p.id in ?1")
  void deleteFinancialTypes(List<Long> ids);

  // public List<FinancialType> findByActiveTrue();

  public List<FinancialType> findByActiveTrueOrderBySortRankAsc();

  public List<FinancialType> findByValueAndActiveTrue(String value);

  @Query("select financialType.value from FinancialType as financialType where financialType.active=true")
  public List<String> findAllActiveValues();

}
