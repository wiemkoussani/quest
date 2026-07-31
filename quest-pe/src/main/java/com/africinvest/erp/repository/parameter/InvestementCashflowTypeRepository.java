package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface InvestementCashflowTypeRepository extends
    CrudRepository<InvestementCashflowType, Long>,
    RevisionRepository<InvestementCashflowType, Long, Integer> {

  @Modifying
  @Query("update InvestementCashflowType p set p.active=false where p.id in ?1")
  void deleteInvestementCashflowType(List<Long> ids);

  // public List<InvestementCashflowType> findByActiveTrue();

  public List<InvestementCashflowType> findByActiveTrueOrderBySortRankAsc();

  public List<InvestementCashflowType> findByCode(String code);

  @Query("SELECT i FROM InvestementCashflowType i WHERE i.code IN :codes")
  List<InvestementCashflowType> findByCodes(@Param("codes") List<String> codes);

  @Query("SELECT i FROM InvestementCashflowType i WHERE i.code IN :codes and i.active=true ")
  List<InvestementCashflowType> findByCodesAndActiveTrue(@Param("codes") List<String> codes);

  @Query("select distinct cashflowType.code from InvestementCashflowType as cashflowType where cashflowType.active=true")
  public List<String> findAllActiveCodes();

  @Query("select distinct cashflowType.code from InvestementCashflowType as cashflowType where cashflowType.active=true and cashflowType.type= :type")
  public List<String> findAllCodeByActiveAndType(CashflowTypeEnum type);

  public List<InvestementCashflowType> findByTypeAndActiveTrueOrderBySortRankAsc(
      CashflowTypeEnum type);

  public List<InvestementCashflowType> findByTypeNotAndActiveTrueOrderBySortRankAsc(
      CashflowTypeEnum type);

  List<InvestementCashflowType> findByInstrumentTypeAndActiveTrueOrderBySortRankAsc(InstrumentTypeEnum instrumentType);
}
