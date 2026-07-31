package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.MetricTemplateInstanceMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.custom.ResourceNotFoundException;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.specification.MetricTemplateInstanceSpecification;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceSearchService;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceService;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricValueUtilsService;
import com.africinvest.erp.service.Investor.IInvestorScenariosVisibilityService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.utils.IdentifierComparator;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricTemplateInstanceServiceImpl implements IMetricTemplateInstanceService {

  private static final String AT_ENTRY = "At Entry";
  private static final String AT_AS_OF_DATE = "At As Of Date";
  private static final String SUMMARY_FIELD = "visible";

  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;

  private final MetricTemplateInstanceMapper metricTemplateInstanceMapper;

  private final CompanyRepository companyRepository;

  private final TemplateMapper templateMapper;

  private final OrderedParameterRepository orderedParameterRepository;

  private final TemplateInstanceRepository templateInstanceRepository;

  private final TemplateRepository templateRepository;

  private final ParameterRepository parameterRepository;

  private final ParameterMapper parameterMapper;

  private final IInvestorScenariosVisibilityService investorScenariosVisibilityService;

  private final IMetricUtilsService utils;
  private final IMetricTemplateInstanceSearchService metricTemplateInstanceSearchService;
  private final IMetricValueUtilsService metricValueUtilsService;

  private final CompanyMetricUtilsServiceImpl companyMetricUtilsService;

  private final IDocumentService documentService;

  private final DocumentRepository documentRepository;

  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;

  private final SessionBean sessionBean;

  @Override
  public ResultListWrapper<MetricTemplateInstanceDto> getPage(int page, SpecificationConfig specificationConfig, int itemsPerPage,
      String category, MetricsListFilterDto metricsListFilterDto) {
    List<String> searchFields = new ArrayList<>(
        Arrays.asList("categoryParam.value", "template.name", "period.identifier", "document.name"));
    specificationConfig.setSearchFields(searchFields);
    Page<MetricTemplateInstance> metricsTemplateInstancePage;
    Specification<MetricTemplateInstance> specification = Specification.where(
        new EntitySpecification<>(getMetricSpecification(null, category, null, null, null, null, null, metricsListFilterDto.getCompanies(),
            metricsListFilterDto.getCategories()), specificationConfig));
    metricsTemplateInstancePage = metricTemplateInstanceRepository.findAll(specification, PageRequest.of(page - 1, itemsPerPage));
    List<MetricTemplateInstance> metricsTemplateInstanceList = metricsTemplateInstancePage.getContent();
    Long total = metricsTemplateInstancePage.getTotalElements();
    List<MetricTemplateInstanceDto> dtoList = getMetricTemplateInstanceDtoAndSetPermissionLevel(metricsTemplateInstanceList);
    return new ResultListWrapper<>(total, dtoList);
  }

  List<MetricTemplateInstanceDto> getMetricTemplateInstanceDtoAndSetPermissionLevel(
      List<MetricTemplateInstance> metricsTemplateInstanceList) {
    Set<OwnedEntityDealOrFundRelated> ownedEntity = metricsTemplateInstanceList.stream()
        .collect(Collectors.toSet());
    Map<Long, Long> privilegeMapMetrics = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_METRICS, null);
    Map<Long, Long> privilegeMapImpact = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_ESG, null);
    Map<Long, Long> privilegeMapFinancial = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_FINANCIALS, null);

    List<MetricTemplateInstanceDto> dtoList = metricTemplateInstanceMapper.metricTemplateInstanceListToMetricTemplateInstanceDtoList(
        metricsTemplateInstanceList);

    for (MetricTemplateInstanceDto dto : dtoList) {
      setPermissionLevelForDto(dto, privilegeMapMetrics, privilegeMapImpact, privilegeMapFinancial);
    }

    return dtoList;
  }


  private void setPermissionLevelForDto(MetricTemplateInstanceDto dto,
      Map<Long, Long> privilegeMapMetrics,
      Map<Long, Long> privilegeMapImpact,
      Map<Long, Long> privilegeMapFinancial) {

    Long defaultPermission = privilegeMapMetrics.getOrDefault(dto.getId(), PrivilegeLevelsConstants.NO_ACCESS);

    switch (dto.getCategory()) {
      case "Financial":
        dto.setPermissionLevel(
            Math.max(defaultPermission, privilegeMapFinancial.getOrDefault(dto.getId(), PrivilegeLevelsConstants.NO_ACCESS)));
        break;
      case "Impact Data":
        dto.setPermissionLevel(
            Math.max(defaultPermission, privilegeMapImpact.getOrDefault(dto.getId(), PrivilegeLevelsConstants.NO_ACCESS)));
        break;
      default:
        dto.setPermissionLevel(defaultPermission);
        break;
    }
  }

  @Override
  public MetricTemplateInstanceDto saveMetricTemplateInstance(MetricTemplateInstanceDto metricTemplateInstanceDto) {
    MetricTemplateInstance metricTemplateInstance = metricTemplateInstanceMapper.metricTemplateInstanceDtoToMetricTemplateInstance(
        metricTemplateInstanceDto);
    if (metricTemplateInstanceDto.getDocument() != null) {
      metricTemplateInstance.setDocument(documentService.removeStagingTagFromDocument(metricTemplateInstanceDto.getDocument()));
    }
    return metricTemplateInstanceMapper.metricTemplateInstanceToMetricTemplateInstanceDto(
        metricTemplateInstanceRepository.save(metricTemplateInstance));
  }

  @Override
  @Transactional
  public MetricTemplateInstanceDto updateMetricTemplateInstance(Long metricTemplateInstanceId,
      MetricTemplateInstanceDto metricTemplateInstanceDto) {
    MetricTemplateInstance metricTemplateInstance = metricTemplateInstanceRepository.findById(metricTemplateInstanceId).orElseThrow();
    metricTemplateInstance.setPeriod(metricTemplateInstanceDto.getPeriod());
    metricTemplateInstance.getTemplateData().setSubmission(metricTemplateInstanceDto.getTemplateData());
    if (metricTemplateInstanceDto.getTemplateInstanceId() != null) {
      metricTemplateInstance.setTemplateInstance(
          templateInstanceRepository.findById(metricTemplateInstanceDto.getTemplateInstanceId()).orElseThrow());
    }
    if (metricTemplateInstanceDto.getTemplateDto() != null) {
      metricTemplateInstance.setTemplate(templateMapper.templateDtoToTemplate(metricTemplateInstanceDto.getTemplateDto()));
    }
    if (metricTemplateInstanceDto.getDocument() != null) {
      metricTemplateInstance.setDocument(documentService.removeStagingTagFromDocument(metricTemplateInstanceDto.getDocument()));
    }
    metricTemplateInstance.setDate(metricTemplateInstanceDto.getDate());
    if (metricTemplateInstance.getReviews().size() > 0) {
      metricTemplateInstance.getLastReview().getTemplateData().setSubmission(metricTemplateInstanceDto.getTemplateData());
    }
    return metricTemplateInstanceMapper.metricTemplateInstanceToMetricTemplateInstanceDto(metricTemplateInstance);
  }

  @Override
  public void deleteMetricTemplateInstanceDto(Long id) {
    metricTemplateInstanceRepository.deleteById(id);
  }

  @Override
  public ResultListWrapper<MetricTemplateInstanceDto> getPageByCompany(Long companyId, int page, int itemsPerPage, String category,
      boolean atEntryPeriod, SpecificationConfig specificationConfig) {
    List<String> searchFields = new ArrayList<>(
        Arrays.asList("categoryParam.value", "template.name", "period.identifier", "document.name"));
    specificationConfig.setSearchFields(searchFields);
    Specification<MetricTemplateInstance> specification = Specification.where(
        new EntitySpecification<>(
            getMetricSpecification(companyId, category, null, null, null, null, null, new ArrayList<>(), new ArrayList<>()),
            specificationConfig));
    Page<MetricTemplateInstance> metricTemplateInstanceList;
    PageRequest pageRequest = PageRequest.of(page - 1, itemsPerPage);
    if (atEntryPeriod) {
      specification = Specification.where(
          new EntitySpecification<>(
              getMetricSpecification(companyId, category, AT_ENTRY, null, null, null, null, new ArrayList<>(), new ArrayList<>()),
              specificationConfig));
      metricTemplateInstanceList = metricTemplateInstanceRepository.findAll(specification, pageRequest);
    } else {
      metricTemplateInstanceList = metricTemplateInstanceRepository.findAll(specification, pageRequest);
    }
    List<MetricTemplateInstance> metricTemplateInstances = metricTemplateInstanceList.getContent();
    Long total = metricTemplateInstanceList.getTotalElements();
    List<MetricTemplateInstanceDto> dtoList = getMetricTemplateInstanceDtoAndSetPermissionLevel(metricTemplateInstances);
    return new ResultListWrapper<>(total, dtoList);
  }

  private MetricTemplateInstanceSpecification getMetricSpecification(Long companyId, String category, String identifier, Long templateId,
      Long scinarioId, Integer year, PeriodTypeEnum period, List<Long> companiesFilter, List<Long> categoriesFilter) {
    List<Long> companies = new ArrayList<>();
    List<Long> categories = new ArrayList<>();
    List<Long> templates = new ArrayList<>();
    List<String> identifiers = new ArrayList<>();
    List<Long> scenarios = new ArrayList<>();
    List<Integer> years = new ArrayList<>();
    List<PeriodTypeEnum> periodicity = new ArrayList<>();
    if (companiesFilter != null && !companiesFilter.isEmpty()) {
      companies.addAll(companiesFilter);
    }
    if (categoriesFilter != null && !categoriesFilter.isEmpty()) {
      categories.addAll(categoriesFilter);
    }
    if (companyId != null) {
      companies.add(companyId);
    }
    if (templateId != null) {
      templates.add(templateId);
    }
    if (identifier != null) {
      identifiers.add(identifier);
    }
    if (scinarioId != null) {
      scenarios.add(scinarioId);
    }
    if (year != null) {
      years.add(year);
    }
    if (period != null) {
      periodicity.add(period);
    }

    AccessRightsDealSpecification accessRightsDealSpecificationMetricsRelated = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(
            AccessRightsStaticSectionEnum.PIPELINE_METRICS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_METRICS));

    AccessRightsDealSpecification accessRightsDealSpecificationImpactDataRelated = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(
            AccessRightsStaticSectionEnum.PIPELINE_ESG),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_ESG));

    AccessRightsDealSpecification accessRightsDealSpecificationFinancialRelated = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(
            AccessRightsStaticSectionEnum.PIPELINE_FINANCIALS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_FINANCIALS));
    return new MetricTemplateInstanceSpecification(companies, category, templates, identifiers, scenarios, years, periodicity,
        accessRightsDealSpecificationImpactDataRelated, accessRightsDealSpecificationFinancialRelated,
        accessRightsDealSpecificationMetricsRelated, categories);
  }


  @Override
  public boolean verifyExitingTemplateMetricInstance(MetricTemplateInstanceDto dto) {

    return metricTemplateInstanceRepository.findByCompanyIdAndPeriodIdentifierAndTemplateId(dto.getCompany().getId(),
        dto.getPeriod().getIdentifier(), dto.getTemplateDto().getId()).size() != 0;
  }


  @Override
  @Transactional
  public void removeMetricTemplateInstanceByCategoryAndIdentifierAndCompanyId(Long companyId, String category, String identifier) {
    boolean isCategoryAll = (category == null || "null".equals(category));
    if (isCategoryAll) {
      metricTemplateInstanceRepository.deleteByCompanyIdAndPeriodIdentifier(companyId, identifier);
    } else {
      metricTemplateInstanceRepository.deleteByCompanyIdAndPeriodIdentifierAndCategoryParamValue(companyId, identifier, category);
    }
  }


  @Override
  public List<ParameterDto> getMetricsCategories() {
    List<Parameter> categories = parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.METRIC_CATEGORY);
    return parameterMapper.parameterListToParameterDtoList(categories);
  }

  @Override
  public List<String> getMetricCategoryNames() {
    List<String> categoryNames = getMetricsCategories()
        .stream()
        .map(ParameterDto::getValue)
        .collect(Collectors.toList());
    if (categoryNames.isEmpty()) {
      throw new ResourceNotFoundException("No Metric Category Found.");
    }
    return categoryNames;
  }

  @Override
  public List<MetricValueDto> extractVisibleMetricsByTemplate(String templateName) {
    List<MetricValueDto> visibleMetrics = new ArrayList<MetricValueDto>();
    TemplateInstance lastTemplateInstance = templateInstanceRepository.findFirstByTemplateNameOrderByCreationTimeDesc(templateName);
    JSONObject schema = new JSONObject(lastTemplateInstance.getRepresentation());
    JSONArray components = schema.getJSONArray("components");
    for (int i = 0; i < components.length(); i++) {
      JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fieldsetComponents.length(); j++) {
        if (fieldsetComponents.getJSONObject(j).optBoolean(SUMMARY_FIELD, false)) {
          MetricValueDto metric = metricValueUtilsService.createMetricValue(templateName, components, i, fieldsetComponents, j);
          visibleMetrics.add(metric);
        }
      }

    }
    return visibleMetrics;
  }

  @Override
  public List<DraggableCompanyMetric> fetchFinancialsMetrics(List<Long> selectedCompanies, DatePeriodFilter datePeriodFilter,
      List<TemplateMetric> selectedMetrics) {
    List<DraggableCompanyMetric> result = new ArrayList<>();
    List<Long> templateInstanceIdList = new ArrayList<>();
    for (TemplateMetric aSelectedMetric : selectedMetrics) {
      templateInstanceIdList.add(aSelectedMetric.getTemplateInstanceId());
    }
    List<MetricTemplateInstance> fetchedMetricTemplateInstanceList = (List<MetricTemplateInstance>) metricTemplateInstanceRepository.fetchByCompanyAndPeriodAndMetricsByTemplateInstance(
        selectedCompanies, datePeriodFilter, templateInstanceIdList).getResults();

    Map<Long, List<AbstractMap.SimpleEntry<String, String>>> metricKeyByTemplateInstanceId = new HashMap<>();
    for (TemplateMetric aTemplateMetric : selectedMetrics) {
      if (metricKeyByTemplateInstanceId.get(aTemplateMetric.getTemplateInstanceId()) == null) {
        metricKeyByTemplateInstanceId.put(aTemplateMetric.getTemplateInstanceId(), new ArrayList<>());
      }
      metricKeyByTemplateInstanceId.get(aTemplateMetric.getTemplateInstanceId())
          .add(new AbstractMap.SimpleEntry<>(aTemplateMetric.getKey(), aTemplateMetric.getLabel()));
    }
    String minIndentifier = "";
    String maxIndentifier = "";
    SimpleDateFormat mdyFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    if (datePeriodFilter.getInterval().getMin() != null) {
      minIndentifier = "CY." + mdyFormat.format(datePeriodFilter.getInterval().getMin()) + ".FO";
    }
    if (datePeriodFilter.getInterval().getMax() != null) {
      maxIndentifier = "CY." + mdyFormat.format(datePeriodFilter.getInterval().getMax()) + ".FO";
    }

    Set<String> addedMetrics = new HashSet<>();
    for (MetricTemplateInstance aMetricTemplateInstance : fetchedMetricTemplateInstanceList) {
      IdentifierComparator identifierComparator = new IdentifierComparator(orderedParameterRepository);
      if (datePeriodFilter.getInterval().getMin() != null
          && identifierComparator.compare(minIndentifier, aMetricTemplateInstance.getPeriod().getIdentifier()) < 0) {
        continue;
      }
      if (datePeriodFilter.getInterval().getMax() != null
          && identifierComparator.compare(aMetricTemplateInstance.getPeriod().getIdentifier(), maxIndentifier) < 0) {
        continue;
      }
      List<AbstractMap.SimpleEntry<String, String>> fetchedKeys = metricKeyByTemplateInstanceId.get(
          aMetricTemplateInstance.getTemplateInstance().getId());
      if (fetchedKeys != null) {
        for (AbstractMap.SimpleEntry<String, String> fetchedLabelKeyPair : fetchedKeys) {
          DraggableCompanyMetric res = new DraggableCompanyMetric();
          res.setCompanyName(aMetricTemplateInstance.getCompany().getShortName());
          res.setTemplateName(aMetricTemplateInstance.getTemplate().getName());
          res.setKey(fetchedLabelKeyPair.getKey());
          res.setMetricName(fetchedLabelKeyPair.getValue());
          res.setCompanyId(aMetricTemplateInstance.getCompany().getId());
          res.setTemplateInstanceId(aMetricTemplateInstance.getTemplateInstance().getId());
          if (!addedMetrics.add(res.getCompanyName() + '_' + res.getMetricName() + '_' + res.getTemplateName())) {
            continue;
          }
          result.add(res);
        }
      }
    }
    return result;
  }

  @Override
  public ResultListWrapper<CompanyProfile> findProfileByCompany(Company company) {
    return companyMetricUtilsService.findProfileByCompany(company);
  }

  @Override
  @Transactional
  public void resolveConflicts(MetricConflictResolutionDto resolutionDto) {
    List<MetricTemplateInstance> deletedMetrics = new ArrayList<>();
    List<MetricTemplateInstance> preservedMetrics = new ArrayList<>();
    for (MetricTemplateInstanceDto metricDto : resolutionDto.getPreservedMetrics()) {
      preservedMetrics.add(metricTemplateInstanceMapper.metricTemplateInstanceDtoToMetricTemplateInstance(metricDto));
    }
    for (MetricTemplateInstanceDto metricDto : resolutionDto.getDeletedMetrics()) {
      MetricTemplateInstance instance = metricTemplateInstanceMapper.metricTemplateInstanceDtoToMetricTemplateInstance(metricDto);
      instance.setId(metricDto.getId()); // does not make sens to be changed on refactoring(add id set in
      // converter)
      deletedMetrics.add(instance);
    }
    metricTemplateInstanceRepository.deleteAll(deletedMetrics);
    metricTemplateInstanceRepository.saveAll(preservedMetrics);
  }

  @Override
  public List<TemplateDto> checkExistMetricsTemplateInstancesAtEntry(Long companyId, List<TemplateDto> templates) {
    List<TemplateDto> result = new ArrayList<>();
    List<MetricTemplateInstance> metrics = metricTemplateInstanceRepository.findByCompanyAndPeriod(companyId, "At Entry");
    List<Long> templatesIds = new ArrayList<>();
    for (MetricTemplateInstance metricTemplateInstance : metrics) {
      templatesIds.add(metricTemplateInstance.getTemplate().getId());
    }
    for (TemplateDto templateDto : templates) {
      if (!templatesIds.contains(templateDto.getId())) {
        result.add(templateDto);
      }
    }
    return result;
  }

  @Override
  public List<MetricsPeriodSummary> getMetricsSummaryInv(Long companyId, String category) {
    List<MetricsPeriodSummary> result = new ArrayList<>();
    Company company = companyRepository.findById(companyId).orElse(null);
    ScenariosVisibilityParams scenariosVisibilityParams = investorScenariosVisibilityService.getScenariosVisibility();
    List<Long> visibleScenariosIdList = new ArrayList<>();
    for (OrderedParameterDto aVisibleScenario : scenariosVisibilityParams.getScenarios()) {
      visibleScenariosIdList.add(aVisibleScenario.getId());
    }
    List<MetricTemplateInstance> atEntryInstanceList = metricTemplateInstanceSearchService.findAllAtEntry(companyId, category,
        QuestAppTypeEnum.INVESTOR);
    MetricsPeriodSummary atEntrySummary = new MetricsPeriodSummary(AT_ENTRY);
    MetricsPeriodSummary atAsOfDateSummary = new MetricsPeriodSummary(AT_AS_OF_DATE);
    for (MetricTemplateInstance atEntryInstance : atEntryInstanceList) {
      utils.addKeyMetricsInv(atEntrySummary, atEntryInstance);
      MetricTemplateInstance atAsOfDateInstance = utils.getAsOfDateInstance(company, atEntryInstance.getTemplate(), category,
          visibleScenariosIdList, scenariosVisibilityParams.isWithoutScenarioIncluded());
      if (atAsOfDateInstance != null && !atAsOfDateInstance.getPeriod().getIdentifier().equals(AT_ENTRY)) {
        utils.addKeyMetricsInv(atAsOfDateSummary, atAsOfDateInstance);
      }
    }
    result.add(atEntrySummary);
    result.add(atAsOfDateSummary);
    return result;
  }

  @Override
  public List<MetricsPeriodSummary> getMetricsSummary(Long companyId, String category) {
    List<MetricsPeriodSummary> result = new ArrayList<>();
    Company company = companyRepository.findById(companyId).orElse(null);
    List<MetricTemplateInstance> atEntryInstanceList = metricTemplateInstanceSearchService.findAllAtEntry(companyId, category,
        QuestAppTypeEnum.ERP);
    MetricsPeriodSummary atEntrySummary = new MetricsPeriodSummary(AT_ENTRY);
    MetricsPeriodSummary atAsOfDateSummary = new MetricsPeriodSummary(AT_AS_OF_DATE);
    for (MetricTemplateInstance atEntryInstance : atEntryInstanceList) {
      utils.addKeyMetrics(atEntrySummary, atEntryInstance);
      MetricTemplateInstance atAsOfDateInstance = utils.getAsOfDateInstance(company, atEntryInstance.getTemplate(), category);
      if (atAsOfDateInstance != null && !atAsOfDateInstance.getPeriod().getIdentifier().equals(AT_ENTRY)) {
        utils.addKeyMetrics(atAsOfDateSummary, atAsOfDateInstance);
      }
    }
    result.add(atEntrySummary);
    result.add(atAsOfDateSummary);
    return result;
  }


  @Override
  public MetricTemplateInstanceDto findByCompanyAndTemplateAndPeriod(Long companyId, Long templateId, String identifier) {
    Template template = templateRepository.findById(templateId).orElse(null);
    MetricTemplateInstance metricTemplateInstance = metricTemplateInstanceRepository.findDistinctFirstByCompanyIdAndTemplateData_TemplateInstance_TemplateAndPeriod_Identifier(
        companyId, template, identifier);
    MetricTemplateInstanceDto result = metricTemplateInstanceMapper.metricTemplateInstanceToMetricTemplateInstanceDto(
        metricTemplateInstance);
    MetricTemplateInstanceData data = utils.extractLastData(metricTemplateInstance, null);
    result.setTemplateInstanceData(data.getTemplateData().getSubmission());
    result.setSourceDate(data.getSourceDate());
    return result;
  }

  @Override
  @Transactional
  public void setPeriodMark(PeriodMarkRequest request) {
    List<MetricTemplateInstance> oldMarkedInstanceList = metricTemplateInstanceRepository.findAllByCompanyIdAndPeriodMark(
        request.getCompanyId(), request.getMark());
    oldMarkedInstanceList.forEach(metricTemplateInstance -> {
      if (metricTemplateInstance.getPeriod().getPeriodOrDate().equals(DatePeriodEnum.PERIOD)) {
        metricTemplateInstance.setMark(MetricPeriodMarkEnum.PERIOD);
      } else if (metricTemplateInstance.getPeriod().getPeriodOrDate().equals(DatePeriodEnum.DATE)) {
        metricTemplateInstance.setMark(MetricPeriodMarkEnum.DATE);
      }
    });
    if (!request.isRevokeRequest()) {
      List<MetricTemplateInstance> instanceListToMark = metricTemplateInstanceRepository.findAllByCompanyIdAndPeriodIdentifier(
          request.getCompanyId(), request.getIdentifier());
      instanceListToMark.forEach(metricTemplateInstance -> {
        metricTemplateInstance.setMark(request.getMark());
      });
    }
  }


}
