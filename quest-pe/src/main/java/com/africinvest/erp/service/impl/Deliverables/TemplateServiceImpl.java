package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateData;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.TemplateDataDto;
import com.africinvest.erp.dto.deliverables.TemplateDecimalParameters;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.dto.deliverables.TemplateRepresentationDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateDataRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Deliverables.ITemplateService;
import com.africinvest.erp.service.Deliverables.ITemplateSpecificationProvider;
import com.africinvest.erp.service.Parameter.ICurrencyService;
import com.africinvest.erp.service.Parameter.IUnitService;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TemplateServiceImpl implements ITemplateService {

  private final TemplateMapper templateMapper;
  private final TemplateRepository templateRepository;
  private final TemplateDataRepository templateDataRepository;
  private final TemplateInstanceRepository templateInstanceRepository;
  private final ICurrencyService currencyService;
  private final IUnitService unitService;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  private final ParameterMapper parameterMapper;
  private final ParameterRepository parameterRepository;
  private final CompanyRepository companyRepository;
  private final ITemplateSpecificationProvider templateSpecificationProvider;
  private final SessionBean sessionBean;


  @Override
  @Transactional
  public TemplateDto saveTemplate(TemplateDto templateToSaveDto) {
    Template templateToSave = templateMapper.templateDtoToTemplate(templateToSaveDto);
    TemplateInstance templateInstance = new TemplateInstance();
    templateInstance.setRepresentation("{\"components\":[]}");
    templateInstance.setCreationTime(new Date());
    templateInstance.setTemplate(templateToSave);
    templateInstanceRepository.save(templateInstance);
    return templateMapper.templateToTemplateDto(templateRepository.save(templateToSave));
  }

  @Override
  public ResultListWrapper<TemplateDto> getTemplatePage(int page,
      int itemPerPage,
      String sortField,
      String order,
      String groupByField,
      String searchTerm) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig =
        new SpecificationConfig(sortField, order, groupByField, searchTerm);
    Specification<Template> specification =
        this.templateSpecificationProvider.getTemplateFromSpecification(
            specificationConfig, sessionBean.getUser());
    Page<Template> templatePage = templateRepository.findAll(specification, pageRequest);
    List<Template> templateList = templatePage.getContent();
    Long totalTemplate = templatePage.getTotalElements();
    return new ResultListWrapper<>(totalTemplate, templateMapper.templateListToTemplateDtoList(templateList));
  }

  @Override
  @Transactional
  public TemplateDto updateTemplate(Long templateId, TemplateDto templateToUpdate) {
    Template template = templateRepository.findById(templateId).orElse(null);
    template.setCategoryParam(parameterMapper.parameterDtoToParameter(templateToUpdate.getCategoryParam()));
    template.setDescription(templateToUpdate.getDescription());
    template.setName(templateToUpdate.getName());
    template.setDisplayMode(templateToUpdate.getDisplayMode());
    templateRepository.save(template);
    return templateMapper.templateToTemplateDto(template);
  }

  @Override
  @Transactional
  public Void saveTemplateRepresentation(Long templateId, TemplateRepresentationDto dto) {
    Template template = templateRepository.findById(templateId).orElse(null);
    this.saveRepresentation(template, dto);
    return null;
  }

  @Override
  public void saveRepresentation(Template template, TemplateRepresentationDto dto) {
    TemplateInstance templateInstance = new TemplateInstance();
    templateInstance.setCreationTime(new Date());
    templateInstance.setTemplate(template);
    ;
    templateInstance.setRepresentation(formulaExpressionParse(dto.getRepresentation()));
    templateInstanceRepository.save(templateInstance);
    if (dto.isEnableOverwrite()) {
      List<MetricTemplateInstance> metricTemplateInstanceList = metricTemplateInstanceRepository.findByTemplate(template);
      if (!metricTemplateInstanceList.isEmpty()) {
        List<TemplateData> templateDataList = metricTemplateInstanceRepository.findAllByMetricTemplateInstanceIn(
            metricTemplateInstanceList);
        for (TemplateData templateData : templateDataList) {
          templateData.setTemplateInstance(templateInstance);
        }
      }
      for (MetricTemplateInstance metricTemplateInstance : metricTemplateInstanceList) {
        if (metricTemplateInstance.getOriginalTemplateInstance() == null) {
          metricTemplateInstance.setOriginalTemplateInstance(templateInstance);
        }
        metricTemplateInstance.setTemplateInstance(templateInstance);
      }
      metricTemplateInstanceRepository.saveAll(metricTemplateInstanceList);
    }
  }

  private String formulaExpressionParse(String representation) {
    String newRepresentation = "";
    JSONObject representationJsonObject = new JSONObject(representation);
    JSONArray components = representationJsonObject.getJSONArray("components");
    for (int i = 0; i < components.length(); i++) {
      JSONArray fields = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fields.length(); j++) {
        if (fields.getJSONObject(j).has("properties")) {
          JSONObject properties = fields.getJSONObject(j).getJSONObject("properties");
          if (properties.has("hasFormula")) {
            if (properties.getBoolean("hasFormula") == true) {
              JSONObject formula = properties.getJSONObject("formula");
              JSONArray formulaMembers = formula.getJSONArray("formulaMembers");
              for (int k = 0; k < formulaMembers.length(); k++) {
                if (formulaMembers.getJSONObject(k).getString("key").contains("DECIMAL")) {
                  formula.put("formulaExpression", formula.getString("formulaExpression")
                      .replaceAll(formulaMembers.getJSONObject(k).getString("label"), formulaMembers.getJSONObject(k).getString("key")));
                }
              }
              properties.put("formula", formula);
              fields.getJSONObject(j).put("properties", properties);


            }
          }
        }
      }
      components.getJSONObject(i).put("components", fields);

    }
    representationJsonObject.put("components", components);

    newRepresentation = representationJsonObject.toString();

    return newRepresentation;
  }


  @Override
  @Transactional
  public TemplateData saveTemplateData(TemplateDataDto templateDataDto) {
    TemplateInstance templateInstance = templateInstanceRepository.findById(templateDataDto.getTemplateInstanceId()).orElse(null);
    TemplateData templateData =
        templateDataDto.getId() == null ? new TemplateData() : templateDataRepository.findById(templateDataDto.getId()).orElse(null);
    templateData.setSubmission(templateDataDto.getSubmission());
    templateData.setTemplateInstance(templateInstance);
    templateData.setSubmissionTime(new Date());
    return templateDataRepository.save(templateData);
  }

  @Override
  public List<TemplateDto> getAllTemplates() {
    List<Template> templates = templateRepository.findAllBySpecificMetricMetaIsNull();
    return templateMapper.templateListToTemplateDtoList(templates);
  }

  @Override
  public List<Template> getTemplatesByCategory(Parameter categoryParam) {
    return (categoryParam == null) ? templateRepository.findAllBySpecificMetricMetaIsNull()
        : templateRepository.findByCategoryParamAndSpecificMetricMetaIsNull(categoryParam);
  }


  @Override
  public TemplateDecimalParameters getTemplateDecimalParameters() {
    TemplateDecimalParameters response = new TemplateDecimalParameters();
    response.setCurrencies(currencyService.getAllCurrencies());
    response.setUnits(unitService.getActiveUnitList());
    return response;
  }


  @Override
  public TemplateDto cloneTemplate(TemplateDto templateDto) {
    Template clone = templateMapper.cloneTemplate(templateDto);
    Template savedTemplate = templateRepository.save(clone);
    TemplateInstance templateInstance = templateInstanceRepository.findFirstByTemplateIdOrderByCreationTimeDesc(templateDto.getId());
    if (templateInstance != null) {
      TemplateInstance clonedInstance = templateMapper.cloneTemplateInstance(templateInstance);
      clonedInstance.setTemplate(savedTemplate);
      templateInstanceRepository.save(clonedInstance);
    }
    return templateMapper.templateToTemplateDto(savedTemplate);
  }

  @Override
  public Boolean validName(String templateName) {
    int count = templateRepository.countByName(templateName);
    if (count == 0) {
      return false;
    } else {
      return true;
    }
  }


  @Override
  public List<TemplateDto> getTemplatesByMetricCategory(String category) {
    Parameter metricCategory = parameterRepository.findParameterByValueAndTypeAndActiveTrue(category, ParameterTypeEnum.METRIC_CATEGORY)
        .get(0);
    List<TemplateDto> templates = new ArrayList<>();
    for (Template template : this.getTemplatesByCategory(metricCategory)) {
      templates.add(templateMapper.templateToTemplateDto(template));
    }
    return templates;
  }


  @Override
  public List<Company> fetchCompaniesByProfile(Set<CompanyProfile> profiles) {
    List<Company> result = new ArrayList<>();
    List<Long> locationIds = new ArrayList<>();
    List<Long> officeIds = new ArrayList<>();
    List<Long> sectorIds = new ArrayList<>();
    List<Long> primarySectorIds = new ArrayList<>();
    List<Long> secondarySectorIds = new ArrayList<>();
    List<Long> fundsIds = new ArrayList<>();
    List<Long> excludedCompanies = new ArrayList<>();
    for (CompanyProfile profile : profiles) {
      if (profile.getOffice() != null) {
        officeIds.add(profile.getOffice().getId());
      }
      for (Location location : profile.getCountries()) {
        locationIds.add(location.getId());
      }
      for (GICS gics : profile.getSectors()) {
        sectorIds.add(gics.getId());
      }
      for (GICS primarySector : profile.getCompanySector()) {
        primarySectorIds.add(primarySector.getId());
      }
      for (GICS secondarySector : profile.getCompanyGroupIndustry()) {
        secondarySectorIds.add(secondarySector.getId());
      }
      for (Fund fund : profile.getFunds()) {
        fundsIds.add(fund.getId());
      }
    }
    if (!locationIds.isEmpty() || !officeIds.isEmpty() || !sectorIds.isEmpty() || !excludedCompanies.isEmpty() || !fundsIds.isEmpty()) {
      result = (List<Company>) companyRepository.findCompanyByProfile(locationIds, officeIds, sectorIds, primarySectorIds,
          secondarySectorIds, excludedCompanies, fundsIds).getResults();
    }
    return result;
  }

}
