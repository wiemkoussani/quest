package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.CashflowFields;
import java.util.List;

public interface CashflowFieldsRepositoryCustom {
  List<CashflowFields> findAllAtSpecificRevision(Integer revisionId);
}
