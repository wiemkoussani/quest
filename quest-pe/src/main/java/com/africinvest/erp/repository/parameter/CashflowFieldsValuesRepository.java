package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.fund.CashflowFieldValues;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface CashflowFieldsValuesRepository extends CrudRepository<CashflowFieldValues, Long>,
    RevisionRepository<CashflowFieldValues, Long, Integer> {

  @Query("SELECT cfv FROM CashflowFieldValues cfv WHERE cfv.cashflowField.fieldType = :fieldType")
  List<CashflowFieldValues> findAllByCashflowFieldType(@Param("fieldType") CashflowFieldTypeEnum fieldType);
}
