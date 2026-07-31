package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.CatalogMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import com.africinvest.erp.enumerations.MetricSectionTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.*;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Deliverables.ICatalogService;
import com.africinvest.erp.service.Deliverables.ICompanyMetricService;
import com.africinvest.erp.service.Deliverables.ITemplateInstanceService;
import com.africinvest.erp.service.Deliverables.ITemplateService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@EnableAsync
public class CatalogServiceImpl implements ICatalogService {

  private final MetricRepository metricRepository;

  private final MetricSectionRepository metricSectionRepository;

  private final CompanyRepository companyRepository;

  private final TemplateRepository templateRepository;

  private final TemplateInstanceRepository templateInstanceRepository;

  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;

  private final TemplateDataRepository templateDataRepository;

  private final ITemplateService templateService;

  private final ITemplateInstanceService templateInstanceService;

  private final SpecificMetricMetaRepository specificMetricMetaRepository;

  private final ParameterRepository parameterRepository;

  private final CatalogMapper catalogMapper;

  private final ICompanyMetricService companyMetricService;

  private final IParameterTypesService parameterTypesService;


  @Override
  @Transactional
  public List<MetricSectionDto> getCatalog() {
    List<MetricSection> sections = metricSectionRepository.findByActiveTrueAndType(MetricSectionTypeEnum.SECTION);
    sections = sections.stream().filter(metricSection -> metricSection.getSpecificMetricMeta() == null).collect(Collectors.toList());
    List<MetricSectionDto> sectionsDto = new ArrayList<>();
    for (MetricSection section : sections) {
      sectionsDto.add(catalogMapper.metricSectionToMetricSectionDto(section));
    }
    sortCatalogByAlpha(sectionsDto);
    return sectionsDto;
  }

  @Override
  @Transactional
  public List<MetricSectionDto> getfiltredCatalog(String filterWord) {
    List<MetricSection> sections = metricSectionRepository.findByActiveTrueAndTypeAndNameIsContaining(MetricSectionTypeEnum.SECTION,
        filterWord);
    sections = sections.stream().filter(metricSection -> metricSection.getSpecificMetricMeta() == null).collect(Collectors.toList());
    List<MetricSectionDto> sectionsDto = new ArrayList<>();
    for (MetricSection section : sections) {
      sectionsDto.add(catalogMapper.metricSectionToMetricSectionDto(section));
    }
    sortCatalogById(sectionsDto);
    return sectionsDto;
  }

  private void sortCatalogById(List<MetricSectionDto> sectionsDto) {
    sectionsDto.sort(Comparator.comparing(MetricSectionDto::getId).reversed());
  }

  private void sortCatalogByAlpha(List<MetricSectionDto> sectionsDto) {
    sectionsDto.sort(Comparator.comparing(MetricSectionDto::getName));
  }

  @Transactional
  public MetricSectionDto saveMetricSection(MetricSectionDto sectionDto) {
    MetricSection sectionDom;
    MetricSection retrivedSection;
    if (sectionDto.getId() != null) {
      retrivedSection = metricSectionRepository.findById(sectionDto.getId()).orElse(null);
      sectionDom = catalogMapper.metricSectionDtoToMetricSection(sectionDto);
      sectionDom.setCreationDate(retrivedSection.getCreationDate());
    } else {
      sectionDom = catalogMapper.metricSectionDtoToMetricSection(sectionDto);
      sectionDom.setCreationDate(new Date());

    }
    sectionDom.setType(MetricSectionTypeEnum.SECTION);
    sectionDom = metricSectionRepository.save(sectionDom);
    sectionDom.getSubSections().clear();
    Iterator<MetricSectionDto> iteratorSubSection = sectionDto.getSubSections().iterator();
    MetricSection currentSubSection;
    MetricSection retrivedSubSection;
    while (iteratorSubSection.hasNext()) {
      MetricSectionDto subSectionDto = iteratorSubSection.next();
      if (subSectionDto.getId() != null) {
        retrivedSubSection = metricSectionRepository.findById(subSectionDto.getId()).orElse(null);
        currentSubSection = catalogMapper.metricSectionDtoToMetricSection(subSectionDto);
        currentSubSection.setCreationDate(retrivedSubSection.getCreationDate());
      } else {
        currentSubSection = catalogMapper.metricSectionDtoToMetricSection(subSectionDto);
        currentSubSection.setCreationDate(new Date());

      }
      currentSubSection.setParentSection(sectionDom);
      currentSubSection.setType(MetricSectionTypeEnum.SUBSECTION);
      MetricSection savedSubSection = metricSectionRepository.save(currentSubSection);
      savedSubSection.getMetrics().clear();
      Metric currentMetric;
      Metric retrievedMetric;
      Iterator<MetricDto> iteratorMetric = subSectionDto.getMetrics().iterator();
      while (iteratorMetric.hasNext()) {
        MetricDto metricDto = iteratorMetric.next();
        if (metricDto.getId() != null) {
          retrievedMetric = metricRepository.findById(metricDto.getId()).orElse(null);
          currentMetric = catalogMapper.metricDtoToMetric(metricDto);
          currentMetric.setCreationDate(retrievedMetric.getCreationDate());
        } else {
          currentMetric = catalogMapper.metricDtoToMetric(metricDto);
          currentMetric.setCreationDate(new Date());

        }
        currentMetric.setSubSection(savedSubSection);
        savedSubSection.getMetrics().add(currentMetric);
      }
      metricRepository.saveAll(savedSubSection.getMetrics());
      sectionDom.getSubSections().add(savedSubSection);
    }

    return catalogMapper.metricSectionToMetricSectionDto(sectionDom);
  }

  @Override
  @Transactional
  public List<MetricSectionDto> saveCatalog(CatalogConfigurationDto catalogConfig) {
    List<MetricSectionDto> catalogDto = new ArrayList<>();
    if (catalogConfig.getCatalog() != null) {
      for (MetricSectionDto section : catalogConfig.getCatalog()) {
        catalogDto.add(saveMetricSection(section));
      }
    }
    if (!catalogConfig.getDeletedMetrics().isEmpty()) {
      metricRepository.deleteMetrics(catalogConfig.getDeletedMetrics());
    }
    if (!catalogConfig.getDeletedMetricSections().isEmpty()) {
      metricSectionRepository.deleteMetricSections(catalogConfig.getDeletedMetricSections());
    }
    return getCatalog();
  }

  @Override
  public MetricParametersDto getMetricParameters() {
    MetricParametersDto dto = new MetricParametersDto();
    for (MetricReportingFormatEnum format : MetricReportingFormatEnum.values()) {
      dto.getReportingFormat().add(format.toString());
    }
    dto.setLevels(parameterTypesService.getCollectionByType(ParameterTypeEnum.METRIC_LEVEL));
    dto.setQuantityTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.METRIC_QUANTITY_TYPE));
    return dto;
  }

  @Override
  public List<MetricDefinition> getMetricDefinition(Long id) {
    Metric metric = metricRepository.findById(id).orElse(null);
    return metric.getDefinitions();
  }

  private MetricMeta createMeta(Company company, Parameter category, MetricDto metricDto) {
    SpecificMetricMeta specificMetricMeta = new SpecificMetricMeta();
    String templateName = "Specific To " + company.getShortName() + " - " + category.getValue();
    specificMetricMeta.setCategoryParam(category);
    specificMetricMetaRepository.save(specificMetricMeta);
    MetricSection section = new MetricSection();
    specificMetricMeta.setMetricSection(section);
    section.setSpecificMetricMeta(specificMetricMeta);
    section.setCreationDate(new Date());
    section.setName(templateName);
    section.setType(MetricSectionTypeEnum.SECTION);
    MetricSection subSection = new MetricSection();
    subSection.setName(templateName);
    subSection.setType(MetricSectionTypeEnum.SUBSECTION);
    subSection.setParentSection(section);
    metricSectionRepository.save(subSection);
    section.getSubSections().add(subSection);
    metricSectionRepository.save(section);
    company.getSpecificMetricMetaList().add(specificMetricMeta);
    Metric metric = new Metric();
    metric.setCreationDate(new Date());
    metric.setSubSection(subSection);
    metric.setName(metricDto.getName());
    metric.setIdentifier(metricDto.getIdentifier());
    metric.setReportingFormat(metricDto.getReportingFormat());
    subSection.getMetrics().add(metric);
    metricRepository.save(metric);

    Template template = new Template();
    template.setName(templateName);
    template.setCreationTime(new Date());
    specificMetricMeta.setSpecificTemplate(template);
    template.setSpecificMetricMeta(specificMetricMeta);
    template.setCategoryParam(category);
    templateRepository.save(template);
    TemplateInstance templateInstance = new TemplateInstance();
    templateInstance.setTemplate(template);
    templateInstance.setCreationTime(new Date());
    templateInstance.setRepresentation("{\"components\":[{\"type\":\"FIELDSET\",\"label\":\"" + templateName + "\",\"components\":[]}]}");
    JSONObject representationObject = new JSONObject(templateInstance.getRepresentation());
    JSONObject metricObject = insertMetric(metric, representationObject);
    templateInstance.setRepresentation(representationObject.toString());
    templateInstanceRepository.save(templateInstance);
    List<Period> allIndentifiers = companyMetricService.getAllIdentifiersByCompany(company.getId(), category.getValue());
    List<MetricTemplateInstance> metricTemplateInstanceList = new ArrayList<>();
    List<TemplateData> templateDataList = new ArrayList<>();
    allIndentifiers.forEach(period -> {
      TemplateData templateData = new TemplateData();
      templateData.setTemplateInstance(templateInstance);
      templateData.setSubmissionTime(new Date());
      templateData.setSubmission("{}");
      templateDataList.add(templateData);
      MetricTemplateInstance metricTemplateInstance = new MetricTemplateInstance();
      metricTemplateInstance.setDate(new Date());
      metricTemplateInstance.setCompany(company);
      metricTemplateInstance.setTemplate(template);
      metricTemplateInstance.setTemplateInstance(templateInstance);
      metricTemplateInstance.setPeriod(period);
      metricTemplateInstance.setCreationDate(new Date());
      metricTemplateInstance.setTemplateData(templateData);
      metricTemplateInstance.setCategoryParam(category);
      metricTemplateInstanceList.add(metricTemplateInstance);
    });
    templateDataRepository.saveAll(templateDataList);
    metricTemplateInstanceRepository.saveAll(metricTemplateInstanceList);
    MetricMeta metricMeta = new MetricMeta();
    metricMeta.setMetricObject(metricObject);
    metricMeta.setTemplate(template);
    return metricMeta;
  }

  @Override
  @Transactional
  public MetricExcelLikeRow addCompanySpecificMetric(Long companyId, MetricDto metricDto) {
    MetricExcelLikeRow result = new MetricExcelLikeRow();
    MetricValueDto info = new MetricValueDto();
    Company company = companyRepository.findById(companyId).orElse(null);
    SpecificMetricMeta specificMetricMeta;
    List<Parameter> categoryParams = parameterRepository.findParameterByValueAndTypeAndActiveTrue(metricDto.getCategoryLabel(),
        ParameterTypeEnum.METRIC_CATEGORY);
    Parameter category = null;
    if (!categoryParams.isEmpty()) {
      category = categoryParams.get(0);
    }
    if (category == null) {
      throw new IllegalArgumentException();
    }
    MetricMeta metricMeta = new MetricMeta();
    if (company.getSpecificMetricMetaList().stream()
        .noneMatch(specific -> specific.getCategoryParam().getValue().equals(metricDto.getCategoryLabel()))) {
      metricMeta = createMeta(company, category, metricDto);
    } else {
      specificMetricMeta = company.getMetaByCategoryId(metricDto.getCategoryLabel());
      MetricSection section = specificMetricMeta.getMetricSection();
      MetricSection subSection = section.getSubSections().iterator().next();
      Metric metric = new Metric();
      metric.setCreationDate(new Date());
      metric.setSubSection(subSection);
      metric.setName(metricDto.getName());
      metric.setIdentifier(metricDto.getIdentifier());
      metric.setReportingFormat(metricDto.getReportingFormat());
      subSection.getMetrics().add(metric);
      metricRepository.save(metric);

      Template template = specificMetricMeta.getSpecificTemplate();
      metricMeta.setTemplate(template);
      TemplateInstanceDto templateInstanceDto = templateInstanceService.getLastTemplateInstanceByTemplateId(template.getId());
      JSONObject representationObject = new JSONObject(templateInstanceDto.getRepresentation());
      metricMeta.setMetricObject(insertMetric(metric, representationObject));
      TemplateRepresentationDto templateRepresentationDto = new TemplateRepresentationDto();
      templateRepresentationDto.setEnableOverwrite(true);
      templateRepresentationDto.setRepresentation(representationObject.toString());
      templateService.saveRepresentation(template, templateRepresentationDto);

    }

    String templateName = "Specific To " + company.getShortName() + " - " + category.getValue();
    info.setKey(metricMeta.getMetricObject().getString("key"));
    info.setPercentage("true".equals(metricMeta.getMetricObject().getString("isPercentage")));
    info.setGroup(templateName);
    info.setTemplate(templateName);
    info.setFormat(metricDto.getReportingFormat());
    info.setLabel(metricDto.getName());
    result.setInfo(info);
    List<MetricTemplateInstance> metricTemplateInstanceList = metricTemplateInstanceRepository.findAllByCompanyAndTemplate(company,
        metricMeta.getTemplate());
    metricTemplateInstanceList.forEach(metricTemplateInstance -> {
      MetricValueDto value = new MetricValueDto(info);
      value.setValue(null);
      value.setTemplateDataId(metricTemplateInstance.getTemplateData().getId());
      value.setMetricTemplateInstanceId(metricTemplateInstance.getId());
      result.getValues().put(metricTemplateInstance.getPeriod().getIdentifier(), value);
    });
    return result;
  }

  private JSONObject insertMetric(Metric metric, JSONObject representationObject) {
    JSONArray containers = representationObject.getJSONArray("components");
    JSONArray components = containers.getJSONObject(0).getJSONArray("components");
    JSONObject metricObject = convertToJSONObject(metric);
    components.put(metricObject);
    return metricObject;
  }

  private JSONObject convertToJSONObject(Metric metric) {
    JSONObject metricObject = new JSONObject();

    metricObject.put("type", "DECIMAL");
    metricObject.put("label", metric.getName());

    JSONObject properties = new JSONObject();
    properties.put("hasFormula", false);
    properties.put("hasUnit", false);
    metricObject.put("properties", properties);

    metricObject.put("key", "DECIMAL" + ZonedDateTime.now().toInstant().toEpochMilli());

    metricObject.put("disabled", false);
    metricObject.put("visible", "true");
    metricObject.put("entryVisible", "true");
    metricObject.put("required", "false");
    metricObject.put("isPercentage", "false");

    JSONObject investor = new JSONObject();
    investor.put("visible", false);
    investor.put("keyMetric", false);

    JSONObject data = new JSONObject();
    data.put("id", metric.getId());
    data.put("name", metric.getName());
    data.put("definitions", new JSONArray());
    data.put("identifier", metric.getIdentifier());
    data.put("level", "null");
    data.put("quantityType", "null");
    data.put("reportingFormat", metric.getReportingFormat().toString());
    data.put("subSection", "null");
    metricObject.put("data", data);
    return metricObject;
  }
}
