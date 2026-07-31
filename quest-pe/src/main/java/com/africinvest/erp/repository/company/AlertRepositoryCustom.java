package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.AlertFilter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AlertRepositoryCustom {

  public ResultListWrapper<Alert> findAlertCustom(AlertFilter alertFilter, List<Long> companies,
      List<Long> funds,
      List<Long> types, Pageable pageable, boolean isPageable);

  public Page getRemovedAlerts(int page, int itemPerPage);

}
