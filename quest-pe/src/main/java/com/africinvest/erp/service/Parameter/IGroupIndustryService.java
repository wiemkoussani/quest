package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.GroupIndustryDto;
import java.util.List;

public interface IGroupIndustryService {

  public void deleteGroupIndustries(List<Long> list);

  public List<GroupIndustryDto> getGroupIndustriesByIndustries(List<Long> industriesId);
}
