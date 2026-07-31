package com.africinvest.erp.service.portfolio;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import org.springframework.transaction.annotation.Transactional;

public interface IPortfolioAlertsService {
  public AlertDto savePortfolioAlertAndNotifyDealTeam(AlertDto receivable)
      throws DealNotFoundException;


  public ResultListWrapper<AlertDto> getAlerts(int pageNumber, int itemPerPage,
                                               String displayAlertsParam);

  public void deleteAlert(Long id);

  @Transactional
  AlertDto saveAlertAndNotifyDealTeam(AlertDto alert) throws DealNotFoundException;
}
