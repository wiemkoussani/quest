package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.IndustryDto;
import java.util.List;

public interface IIndustryService {

  public void deleteIndustries(List<Long> list);

  List<IndustryDto> getIndustriesBySubIndustries(List<Long> subIndustriesId);

}
