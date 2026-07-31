package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateGroup;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.TemplateGroupDto;
import com.africinvest.erp.dto.deliverables.TemplateGroupPair;
import com.africinvest.erp.repository.deliverable.TemplateGroupRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.ITemplateGroupsService;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TemplateGroupsServiceImpl implements ITemplateGroupsService {

  private final TemplateMapper templateMapper;
  private final TemplateRepository templateRepository;
  private final IMetricUtilsService metricUtilsService;
  private final TemplateGroupRepository templateGroupRepository;
  private final TemplateInstanceRepository templateInstanceRepository;


  @Override
  @Transactional
  public void addGroupToTemplateByTemplateName(TemplateGroupPair request) {
    Template template = templateRepository.findFirstByName(request.getTemplate());
    TemplateInstance templateInstance = templateInstanceRepository.findFirstByTemplateIdOrderByCreationTimeDesc(template.getId());
    JSONObject representationObject = new JSONObject(templateInstance.getRepresentation());
    JSONArray containers = representationObject.getJSONArray("components");
    JSONObject groupToAdd = new JSONObject(
        "{\"type\":\"FIELDSET\",\"label\":\"" + request.getGroup() + "\",\"components\":[]}");
    containers.put(groupToAdd);
    templateInstance.setRepresentation(representationObject.toString());
  }

  @Override
  @Transactional(rollbackFor = DataIntegrityViolationException.class)
  public TemplateGroupDto saveTemplateGroup(TemplateGroupDto req) {
    if (req.getId() == null && templateGroupNameExist(req.getName())) {
      throw new IllegalArgumentException("Template group name must be unique.");
    }
    TemplateGroup templateGroup = null;
    if (req.getId() == null) {
      templateGroup = templateMapper.templateGroupDtoToTemplateGroup(req);
      Parameter categoryParam = metricUtilsService.getParameterFromStringCategory(
          req.getCategory());
      templateGroup.setCategoryParam(categoryParam);
    } else if (req.getId() != null) {
      templateGroup = templateGroupRepository.findById(req.getId()).orElseThrow();
      templateGroup.setName(req.getName());
      templateGroup.getTemplates().clear();
      templateGroup.getTemplates()
          .addAll(templateMapper.templateDtoSetToTemplateSet(req.getTemplates()));
    }
    assert templateGroup != null;
    templateGroupRepository.save(templateGroup);
    return templateMapper.templateGroupToTemplateGroupDto(templateGroup);
  }

  private boolean templateGroupNameExist(String name) {
    return templateGroupRepository.existsByName(name);
  }

  @Override
  public ResultListWrapper<TemplateGroupDto> getTemplateGroup(int page, int itemPerPage,
      String categoryLabel) {
    Page<TemplateGroup> templateGroupPage = templateGroupRepository.findAllByCategory(
        PageRequest.of(page - 1, itemPerPage), categoryLabel);
    return new ResultListWrapper<>(templateGroupPage.getTotalElements(),
        templateMapper.templateGroupListToTemplateGroupDtoList(templateGroupPage.getContent()));
  }

  @Override
  @Transactional
  public TemplateGroupDto deleteTemplateGroup(Long id) {
    TemplateGroup toBeDeleted = templateGroupRepository.findById(id).orElse(null);
    templateGroupRepository.deleteById(id);
    return templateMapper.templateGroupToTemplateGroupDto(toBeDeleted);
  }
}
