package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.ManagementFeesConfigurationDto;
import com.africinvest.erp.dto.fund.ManagementFeesDto;

import java.util.List;

public interface IManagementFeesService {

  ResultListWrapper<ManagementFeesDto> getShareholdingByFundId(Long fundId,
      List<Integer> filteredyears, int page,
      int itemPerPage);


  ResultListWrapper<ManagementFeesDto> calculateStatsPerYear(Long fundId,
      ManagementFeesConfigurationDto configDto);

}
