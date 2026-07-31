package com.africinvest.erp.service.Crm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingActivityFilterDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IActivityFundRaisingService {

  @Transactional
  ResultListWrapper<ActivityFundRaisingDto> getFundRaisingActivityByInvestor(Long id, int page, int itemsPerPage);

  public ResultListWrapper<ActivityFundRaisingDto> getFundRaisingActivitiesPage(
      FundRaisingActivityFilterDto filter,
      PageRequest page, SpecificationConfig specificationConfig);

  public ResultListWrapper<ActivityFundRaisingDto> getFundRaisingActivityByFund(int page,
      int itemsPerPage, Long id);

  public ResultListWrapper<ActivityFundRaisingDto> getFilteredFundRaisingActivity(
      FundRaisingActivityFilterDto filter,
      int page, int itemsPerPage);
}
