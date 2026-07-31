package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.dto.deliverables.TemplateInstanceDto;
import com.africinvest.erp.exception.TemplateInstanceNotFoundException;
import com.africinvest.erp.exception.TemplateNotFoundException;

public interface ITemplateInstanceService {

  TemplateInstanceDto getLastTemplateInstanceByTemplateId(Long templateId)
      throws TemplateInstanceNotFoundException;

  TemplateInstanceDto getTemplateInstanceById(Long templateInstanceId);

  boolean verifyRelatedMetricTemplateInstance(Long templateId) throws TemplateNotFoundException;

  TemplateInstance getLastTemplateInstance(Long templateId);

}
