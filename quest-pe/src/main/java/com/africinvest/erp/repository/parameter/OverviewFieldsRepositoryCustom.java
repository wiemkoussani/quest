package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.OverviewFields;
import java.util.List;

public interface OverviewFieldsRepositoryCustom {
  List<OverviewFields> findAllAtSpecificRevision(Integer revisionId);
}
