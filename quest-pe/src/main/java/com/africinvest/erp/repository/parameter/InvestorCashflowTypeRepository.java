package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface InvestorCashflowTypeRepository extends CrudRepository<InvestorCashflowType, Long>,
    RevisionRepository<InvestorCashflowType, Long, Integer> {

  @Modifying
  @Query("update InvestorCashflowType p set p.active=false where p.id in ?1")
  void deleteInvestorCashflowType(List<Long> ids);

  // public List<InvestorCashflowType> findByActiveTrue();

  public List<InvestorCashflowType> findByActiveTrueOrderBySortRankAsc();

  public List<InvestorCashflowType> findByCodeAndActiveTrue(String code);

  @Query("select distinct cashflowType.code from InvestorCashflowType as cashflowType where cashflowType.active=true")
  public List<String> findCodesByActiveTrue();

  public List<InvestorCashflowType> findByActiveTrueAndTypeOrderBySortRankAsc(
      InvestorCashflowTypeEnum type);

  @Query("select distinct cashflowType.code from InvestorCashflowType cashflowType where cashflowType.active = true AND cashflowType.type = ?1")
  public List<String> findNoticeCodesByActiveTrueAndCashflowType(InvestorCashflowTypeEnum type);

  public List<InvestorCashflowType> findByCode(String code);

}
