package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.task.DeliverableTaskDispatch;
import com.africinvest.erp.domain.task.DeliverableTaskInstance;
import com.africinvest.erp.domain.task.DeliverableTaskInstanceValidation;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.enumerations.DeliverableTemplateSelectionStrategyEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.DeliverableConflictFoundException;
import com.africinvest.erp.repository.deliverable.*;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceRepository;
import com.africinvest.erp.service.Deliverables.IDealMetricsService;
import com.africinvest.erp.service.Deliverables.IDeliverableTaskMetricsService;
import com.africinvest.erp.service.Deliverables.ISpreadsheetService;
import com.africinvest.erp.service.importExcel.IMetricTemplateInstanceDataImportService;
import com.africinvest.utils.constants.RegexConstants;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeliverableTaskMetricsServiceImpl implements IDeliverableTaskMetricsService {


  public static final int EXPECTED_PARTS_COUNT = 4;
  private final TemplateMapper templateMapper;
  private final DeliverableTaskInstanceRepository deliverableTaskInstanceRepository;
  private final TemplateDataRepository templateDataRepository;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  private final TemplateInstanceRepository templateInstanceRepository;
  private final ParameterRepository parameterRepository;
  private final ParameterMapper parameterMapper;
  private final MetricConfigurationRepository metricConfigurationRepository;
  private final OrderedParameterRepository orderedParameterRepository;
  private final IMetricTemplateInstanceDataImportService templateDataImportServiceImpl;
  private final IDealMetricsService metricsService;
  private final ISpreadsheetService spreadsheetService;
  private final CompanyMetricResponsibleRepository companyMetricResponsibleRepository;
  private final TemplateRepository templateRepository;


  @Override
  public MetricFilterDto getFilterParameters(Long taskInstanceId, String category) {
    MetricFilterDto params = new MetricFilterDto();
    DeliverableTaskInstance taskInstance = deliverableTaskInstanceRepository.findById(
        taskInstanceId).orElse(null);
    List<Template> templates = applyTemplateFetchStrategy(taskInstance.getCompanyValidator(),
        taskInstance.getTaskDispatch());
    if (category.equals("null")) {
      params.setTemplates(
          new LinkedHashSet<>(templateMapper.templateListToTemplateDtoList(templates)));
    } else {
      for (Template template : templates) {
        if (template.getCategoryParam().getValue().equals(category)) {
          params.getTemplates().add(templateMapper.templateToTemplateDto(template));
        }
      }
    }
    List<OrderedParameter> scenarios = orderedParameterRepository
        .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.DELIVERABLE_SCENARIO);
    for (OrderedParameter parameter : scenarios) {
      params.getScenario().add(parameterMapper.orderedParameterToOrderedParameterDto(parameter));
    }
    return params;
  }


  public Set<Template> fetchTemplatesByCompanyAndCategoryConfiguration(Company company,
      String categoryName) {
    Set<Template> result = new LinkedHashSet<>();
    result.addAll(getAllTemplatesMetricsByCompanyAndCategory(company, categoryName));
    return result;

  }

  public Set<Template> getAllTemplatesMetricsByCompanyAndCategory(Company company, String categoryName) {
    Set<Template> results = new LinkedHashSet<>();
    Parameter category = parameterRepository
        .findParameterByValueAndTypeAndActiveTrue(categoryName, ParameterTypeEnum.METRIC_CATEGORY)
        .get(0);
    results = company.getCategorySpreadsheetConfiguration(category).getCustomAffectationTemplates().stream().collect(Collectors.toSet());
    return results;
  }

  @Override
  public List<EmptyMandatoryFieldsLocation> verifyMandatoryFields(Long deliverableTaskInstanceId,
      String category,
      MetricFilterDto filter) {
    List<EmptyMandatoryFieldsLocation> result = new ArrayList<>();
    MetricFilterDto params = getFilterParameters(deliverableTaskInstanceId, category);
    Set<TemplateDto> allTemplates = params.getTemplates();
    allTemplates.forEach(templateDto -> {
      filter.getTemplates().clear();
      filter.getTemplates().add(templateDto);
      Map<String, List<MetricValueDto>> templateDataSubmission = metricsService
          .getTaskMetricsByCompany(deliverableTaskInstanceId, category, filter);
      result.addAll(hasEmptyMandatoryFields(templateDataSubmission));
    });
    return result;
  }

  public List<EmptyMandatoryFieldsLocation> hasEmptyMandatoryFields(
      Map<String, List<MetricValueDto>> templateDataSubmission) {
    List<EmptyMandatoryFieldsLocation> result = new ArrayList<>();
    templateDataSubmission.entrySet().stream().filter(entry -> !entry.getKey().equals(""))
        .forEach(entry -> {
          List<EmptyMandatoryFieldsLocation> submissionEmptyMandatoryFields = entry.getValue()
              .stream()
              .filter(metricValueDto -> metricValueDto.isRequired()
                  && metricValueDto.getValue() == null)
              .map(metricValueDto -> new EmptyMandatoryFieldsLocation(metricValueDto.getTemplate(),
                  entry.getKey(), metricValueDto.getLabel()))
              .collect(toList());
          result.addAll(submissionEmptyMandatoryFields);
        });
    return result;
  }


  public List<MetricTemplateInstance> checkForMetricInstanceConflicts(Company company,
      Template template,
      String identifier) {
    List<MetricTemplateInstance> existingMetrics = metricTemplateInstanceRepository
        .findByCompanyAndPeriodIdentifierAndTemplate(company, identifier, template);
    String[] parts = identifier.split(RegexConstants.DOT_SPLIT);
    if (parts.length == EXPECTED_PARTS_COUNT) {
      String shortidentifier = StringUtils.join(Arrays.copyOfRange(parts, 1, EXPECTED_PARTS_COUNT), ".");
      existingMetrics.addAll(
          metricTemplateInstanceRepository.findByCompanyAndPeriodIdentifierAndTemplate(company,
              shortidentifier, template));
      String oppositeYearType = (parts[0].equals("CY")) ? "FY." : "CY.";
      existingMetrics.addAll(
          metricTemplateInstanceRepository.findByCompanyAndPeriodIdentifierAndTemplate(company,
              oppositeYearType + shortidentifier, template));
    } else {
      existingMetrics.addAll(
          metricTemplateInstanceRepository.findByCompanyAndPeriodIdentifierAndTemplate(company,
              "CY." + identifier, template));
      existingMetrics.addAll(
          metricTemplateInstanceRepository.findByCompanyAndPeriodIdentifierAndTemplate(company,
              "FY." + identifier, template));
    }
    return existingMetrics;
  }

  @Transactional
  @Override
  public TemplateInstanceDto getTaskRelatedTemplateInstance(Long taskId) {
    return null;
  }

  @Override
  public TemplateData initEmptyTemplateData(Template template) {
    TemplateData templateData = new TemplateData();
    String submission = templateDataImportServiceImpl.constructSubmissionFomTemplate(template);
    templateData.setSubmission(submission);
    templateData.setSubmissionTime(null);
    TemplateInstance templateInstance = templateInstanceRepository
        .findFirstByTemplateIdOrderByCreationTimeDesc(template.getId());
    templateData.setTemplateInstance(templateInstance);
    return templateDataRepository.save(templateData);
  }

  @Override
  public List<Template> applyTemplateFetchStrategy(Company company,
      DeliverableTaskDispatch taskDispatch) {
    List<Template> result = new ArrayList<>();
    if (taskDispatch.getTemplateSelectionStrategy()
        == DeliverableTemplateSelectionStrategyEnum.Manually) {
      result.addAll(taskDispatch.getTemplateList());
    } else if (taskDispatch.getTemplateSelectionStrategy()
        == DeliverableTemplateSelectionStrategyEnum.AutoSelect) {
      for (Parameter category : taskDispatch.getCategoryList()) {
        result.addAll(
            fetchTemplatesByCompanyAndCategoryConfiguration(company, category.getValue()));

        taskDispatch.getTemplateList().addAll(result);
      }
    }
    List<Template> emptyTemplates = new ArrayList<>();
    for (Template template : result) {
      if (!templateInstanceRepository.existsByTemplate(template)) {
        emptyTemplates.add(template);
      }
    }
    result.removeAll(emptyTemplates);
    return result;
  }

  @Override
  public void saveTaskMetrics(int overwriteConflicts, DeliverableTaskInstanceValidation task) throws DeliverableConflictFoundException {
    List<MetricTemplateInstance> metricsToSave = new ArrayList<>();
    List<MetricTemplateInstance> allConflicts = new ArrayList<>();
    for (DeliverablePeriodTaskInstance periodTask : task.getDeliverableTaskInstance()
        .getPeriodTaskInstanceList()) {
      MetricTemplateInstance metric = new MetricTemplateInstance();
      metric.setCategoryParam(
          periodTask.getTemplateData().getTemplateInstance().getTemplate()
              .getCategoryParam());  // to be
      metric.setTemplateData(periodTask.getTemplateData());
      metric.setTemplate(periodTask.getTemplateData().getTemplateInstance().getTemplate());
      metric.setPeriod(
          periodTask.getPeriodIdentifier().getScenarioPeriod()); // to be checked after duplicated
      metric.setTemplateInstance(periodTask.getTemplateData().getTemplateInstance());
      metric.setCompany(periodTask.getTaskInstance().getCompanyValidator());
      metricsToSave.add(metric);

      //TODO replace MetricConfiguration
      MetricConfiguration config = metricConfigurationRepository
          .findByCompanyAndCategoryParam(metric.getCompany(),
              metric.getTemplate().getCategoryParam());
      if (config != null) {
        if (!config.getIdentifiers().contains(metric.getPeriod().getIdentifier())) {
          config.getIdentifiers().add(metric.getPeriod().getIdentifier());
        }
      }

      List<MetricTemplateInstance> conflicts = checkForMetricInstanceConflicts(
          task.getDeliverableTaskInstance().getCompanyValidator(), metric.getTemplate(),
          metric.getPeriod().getIdentifier());
      allConflicts.addAll(conflicts);
      if (!allConflicts.isEmpty() && overwriteConflicts == 0) {
        StringBuilder msg = new StringBuilder("Conflict detected. Company has metrics in: ");
        for (MetricTemplateInstance conflict : conflicts) {
          String templateName = conflict.getTemplate().getName();
          String identifier = conflict.getPeriod().getIdentifier();
          msg.append(identifier).append("/").append(templateName).append(", ");
        }
        throw new DeliverableConflictFoundException(msg.toString());
      } else if (!conflicts.isEmpty() && overwriteConflicts == 1) {
        for (MetricTemplateInstance conflict : allConflicts) {
          conflict.setCompany(null);
        }
      }
    }
    for (MetricTemplateInstance metricToSave : metricsToSave) {
      try {
        spreadsheetService.addIdentifier(metricToSave.getCompany().getId(),
            metricToSave.getCategoryParam().getValue(), metricToSave.getPeriod());
      } catch (IllegalArgumentException ignored) {
        // it means identifier already exists
      } catch (CompanyNotFoundException e) {
        e.printStackTrace();
      }
      spreadsheetService.addTemplate(metricToSave.getCompany().getId(),
          metricToSave.getCategoryParam().getValue(),
          metricToSave.getTemplateData().getTemplateInstance().getTemplate());
    }

    metricTemplateInstanceRepository.saveAll(metricsToSave);
  }

  @Override
  public boolean checkIfTemplateCompanyMetricResponsibleIsEmpty(List<Template> templates, List<Parameter> categoryList,
      List<Company> companyList,
      List<Parameter> categories) {
    for (Template template : templates) {
      Template templateInstance = templateRepository.findById(template.getId()).orElse(null);
      if (!categoryList.contains(templateInstance.getCategoryParam())) {
        categoryList.add(templateInstance.getCategoryParam());
      }
    }

    for (Company company : companyList) {
      List<CompanyMetricResponsible> companyMetricResponsibleList = companyMetricResponsibleRepository
          .findAllByCompanyIdAndCategoryParamIdIn(company.getId(), categories.stream()
              .map(Parameter::getId)
              .collect(Collectors.toList()));

      if (companyMetricResponsibleList.isEmpty()) {
        return false;
      }
      for (CompanyMetricResponsible companyMetricResponsible : companyMetricResponsibleList) {
        if (categoryList.contains(companyMetricResponsible.getCategoryParam())
            && companyMetricResponsible.getResponsibles().isEmpty()) {
          return false;
        }
      }
    }

    return true;
  }

  @Override
  public Map<AIUser, List<Parameter>> createResponsibleToCategoryMapByCompanyIdAndCategoryIds(Long companyId, List<Long> categoryIds) {
    Map<AIUser, List<Parameter>> responsibleValidators;
    List<CompanyMetricResponsible> responsibles = companyMetricResponsibleRepository
        .findAllByCompanyIdAndCategoryParamIdIn(companyId, categoryIds);
    responsibleValidators = mapResponsiblesToCategories(responsibles);
    return responsibleValidators;
  }

  public Map<AIUser, List<Parameter>> mapResponsiblesToCategories(List<CompanyMetricResponsible> responsiblesList) {
    Map<AIUser, List<Parameter>> responsibleCategoryMap = new HashMap<>();
    for (CompanyMetricResponsible responsible : responsiblesList) {
      Set<AIUser> users = responsible.getResponsibles();
      Parameter category = responsible.getCategoryParam();
      for (AIUser user : users) {
        if (responsibleCategoryMap.containsKey(user)) {
          responsibleCategoryMap.get(user).add(category);
        } else {
          List<Parameter> categories = new ArrayList<>();
          categories.add(category);
          responsibleCategoryMap.put(user, categories);
        }
      }
    }
    return responsibleCategoryMap;
  }

  @Override
  public List<AIUser> getCompanyMetricResponsiblesByCompanyIdAndTemplates(List<Template> templates, Long companyId) {
    List<AIUser> result = new ArrayList<>();
    List<Long> categoryIds = new ArrayList<>();

    for (Template template : templates) {
      categoryIds.add(template.getCategoryParam().getId());
    }
    List<CompanyMetricResponsible> responsibles = companyMetricResponsibleRepository.findAllByCompanyIdAndCategoryParamIdIn(
        companyId, categoryIds);
    for (CompanyMetricResponsible responsible : responsibles) {
      result.addAll(responsible.getResponsibles());
    }
    return result;
  }


}
