package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.TemplateMatchingDto;

public interface ITemplateMatchingService {

  ResultListWrapper<TemplateMatchingDto> getPage(int page, int itemsPerPage);

  TemplateMatchingDto save(TemplateMatchingDto templateMatchingDto);

  Boolean checkExistence(Long firstTemplateInstanceId, Long secondTemplateInstanceId);
}
