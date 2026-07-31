package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.dto.deliverables.TemplateInstanceDto;
import com.africinvest.erp.exception.TemplateInstanceNotFoundException;
import com.africinvest.erp.exception.TemplateNotFoundException;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.ITemplateInstanceService;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TemplateInstanceServiceImpl implements ITemplateInstanceService {

  private final TemplateMapper templateMapper;
  private final TemplateRepository templateRepository;
  private final TemplateInstanceRepository templateInstanceRepository;
  private final IMetricUtilsService utils;

  @Override
  public TemplateInstanceDto getLastTemplateInstanceByTemplateId(Long templateId) throws TemplateInstanceNotFoundException {
    TemplateInstance templateInstance = getLastTemplateInstance(templateId);
    if (templateInstance != null && templateInstance.getRepresentation() != null) {
      JSONObject schema = new JSONObject(templateInstance.getRepresentation());
      templateInstance.setRepresentation(utils.updateTemplateRepresentation(schema));
      templateInstanceRepository.save(templateInstance);
    }
    if (templateInstance == null) {
      return null;
    }
    TemplateInstanceDto templateInstanceDto = templateMapper.templateInstanceToTemplateInstanceDto(templateInstance);
    templateInstanceDto.setRepresentation(templateInstance.formulaExpressionParse());
    return templateInstanceDto;
  }

  @Override
  public TemplateInstanceDto getTemplateInstanceById(Long templateInstanceId) {
    return templateMapper.templateInstanceToTemplateInstanceDto(templateInstanceRepository.findById(templateInstanceId).orElse(null));
  }

  @Override
  public boolean verifyRelatedMetricTemplateInstance(Long templateId) throws TemplateNotFoundException {
    Template template = templateRepository.findById(templateId).orElse(null);
    if (template == null) {
      throw new TemplateNotFoundException();
    }
    return templateRepository.verifyRelatedMetricTemplateInstance(templateId) == 1 ? true : false;
  }

  @Override
  public TemplateInstance getLastTemplateInstance(Long templateId) {
    return templateInstanceRepository.findFirstByTemplateIdOrderByCreationTimeDesc(templateId);
  }
}
