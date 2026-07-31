package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.TemplateGroupDto;
import com.africinvest.erp.dto.deliverables.TemplateGroupPair;
import org.springframework.transaction.annotation.Transactional;

public interface ITemplateGroupsService {

  TemplateGroupDto saveTemplateGroup(TemplateGroupDto req);

  ResultListWrapper<TemplateGroupDto> getTemplateGroup(int page, int itemPerPage,
                                                       String categoryLabel);

  TemplateGroupDto deleteTemplateGroup(Long id);

  @Transactional
  void addGroupToTemplateByTemplateName(TemplateGroupPair request);

}
