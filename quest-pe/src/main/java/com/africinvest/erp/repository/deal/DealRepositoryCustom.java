package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.workflow.StatusDto;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface DealRepositoryCustom {

  public ResultListWrapper<Deal> findFilteredDealsByStatusAndWorkflowCluster(
      Long workflowDefinitionId,
      StatusDto status, List<Long> sectors, List<Long> funds, List<Long> offices,
      List<Long> locations,
      List<Long> dealTemperature, Byte combineDealsMode, Byte synonymsMode, Pageable pageable,
      boolean isPageable);

  public ResultListWrapper<Deal> findDealPortfolioCustom(List<Long> sectors, List<Long> funds,
      List<Office> offices,
      List<Long> locations, Date startInvestDate, Date endInvestDate, Date startExitDate,
      Date endExitDate,
      List<Long> africinvestSectors, Pageable pageable, boolean isPageable);

  public ResultListWrapper<Deal> findInvestorDealPortfolioCustom(List<Long> sectors,
      List<Long> funds,
      List<Office> offices, List<Long> locations, Date startInvestDate, Date endInvestDate,
      Date startExitDate,
      Date endExitDate, List<Long> africinvestSectors, Pageable pageable, boolean isPageable);


  public ResultListWrapper<Deal> findGlobalSearchDealByName(String word, AIUser currentUser);


}
