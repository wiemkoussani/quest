package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.dto.SpecificMetricDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.MetricsSchemaInjection;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.*;
import com.africinvest.erp.repository.task.DeliverableTaskDispatchRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceRepository;
import com.africinvest.erp.repository.task.DeliverableTaskRequestRepository;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.ITemplateMetricsService;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class TemplateMetricsServiceImpl implements ITemplateMetricsService {

  private final TemplateRepository templateRepository;
  private final TemplateDataRepository templateDataRepository;
  private final TemplateInstanceRepository templateInstanceRepository;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  private final IMetricUtilsService metricUtilsService;
  private final SpecificMetricMetaRepository specificMetricMetaRepository;
  private final MetricRepository metricRepository;
  private final MetricSectionRepository metricSectionRepository;
  private final CompanyRepository companyRepository;
  private final MetricTemplateInstanceReviewRepository metricTemplateInstanceReviewRepository;
  private final DeliverableTaskRequestRepository deliverableTaskRequestRepository;
  private final DeliverablePeriodTaskInstanceRepository deliverablePeriodTaskInstanceRepository;

  private final DeliverableTaskDispatchRepository deliverableTaskDispatchRepository;
  private final CategorySpreadsheetConfigurationRepository categorySpreadsheetConfigurationRepository;
  private final CrossFormulaRepository crossFormulaRepository;
  private final MetricConfigurationRepository metricConfigurationRepository;
  private final TemplateDefaultAllocationRepository templateDefaultAllocationRepository;
  private final TemplateGroupRepository templateGroupRepository;
  private final MetricRuleRepository metricRuleRepository;
  private final TemplateRuleRepository templateRuleRepository;
  private final DeliverableTaskInstanceRepository deliverableTaskInstanceRepository;

  @Override
  @Transactional
  public void deleteSpecificMetric(SpecificMetricDto specificMetricDto) {
    boolean relatedTemplateAndCatalogToBeDeleted = false;
    int toBeDeletedTemplateElementIndex = -1;
    long toBeDeletedMetricId = -1L;
    Template template = templateRepository.findFirstByName(specificMetricDto.getTemplate());
    TemplateInstance templateInstance = templateInstanceRepository.findFirstByTemplateIdOrderByCreationTimeDesc(template.getId());
    JSONObject definition = new JSONObject(templateInstance.getRepresentation());
    JSONArray array = definition.getJSONArray("components");
    for (int i = 0; i < array.length(); i++) {
      JSONArray componentList = array.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < componentList.length(); j++) {
        if (componentList.getJSONObject(j).getString("key")
            .equalsIgnoreCase(specificMetricDto.getKey())) {
          toBeDeletedTemplateElementIndex = j;
          toBeDeletedMetricId = componentList.getJSONObject(j).getJSONObject("data").getLong("id");
          break;
        }
      }
      if (toBeDeletedTemplateElementIndex != -1) {
        componentList.remove(toBeDeletedTemplateElementIndex);
        if (componentList.isEmpty()) {
          relatedTemplateAndCatalogToBeDeleted = true;
        }
        break;
      }
    }
    templateInstance.setRepresentation(definition.toString());
    SpecificMetricMeta meta = specificMetricMetaRepository.findBySpecificTemplateName(
        template.getName());
    if (relatedTemplateAndCatalogToBeDeleted) {
      deleteRelatedMetricTemplateInstances(template, meta);
      deleteTemplate(template.getId());
      deleteCatalog(meta);
      deleteMeta(meta);
    } else {
      MetricSection metricSection = meta.getMetricSection();
      deleteJustTheMetricFromTheCatalog(toBeDeletedMetricId, metricSection);
    }
  }

  private void deleteJustTheMetricFromTheCatalog(long toBeDeletedMetricId,
                                                 MetricSection metricSection) {
    for (MetricSection subSection : metricSection.getSubSections()) {
      for (Metric metric : subSection.getMetrics()) {
        if (metric.getId().equals(toBeDeletedMetricId)) {
          metric.setActive(false);
        }
      }
    }
  }

  @Transactional
  @Override
  public void removeTemplate(Long templateId) {
    categorySpreadsheetConfigurationRepository.dissociateByTemplateId(templateId);
    crossFormulaRepository.deleteByTemplate_Id(templateId);
    deleteTemplateFromDeliverableTasks(templateId);
    metricConfigurationRepository.deleteMetricConfigurationTemplate(templateId);
    metricTemplateInstanceRepository.deleteByTemplate_Id(templateId);
    templateDefaultAllocationRepository.dissociateByTemplateId(templateId);
    templateGroupRepository.dissociateByTemplateId(templateId);
    metricRuleRepository.dissociateByTemplateId(templateId);
    templateRuleRepository.deleteTemplateRuleCompanyByTemplateId(templateId);
    SpecificMetricMeta meta = specificMetricMetaRepository.findBySpecificTemplate_Id(templateId);
    if (meta != null) {
      deleteCatalog(meta);
      deleteMeta(meta);
    }
    deleteTemplate(templateId);
  }


  @Transactional
  public void deleteTemplate(Long templateId) {
    List<TemplateData> templateDataList = templateDataRepository
        .findAllByTemplateInstanceIn(templateInstanceRepository.findByTemplateId(templateId));
    List<TemplateInstance> templateInstanceList = templateInstanceRepository.findByTemplateId(
        templateId);
    templateDataRepository.deleteAll(templateDataList);
    templateInstanceRepository.deleteAll(templateInstanceList);
    templateRepository.deleteById(templateId);
  }

  @Transactional
  public void deleteTemplateFromDeliverableTasks(Long templateId) {
    // Process deliverable task dispatches
    processDeliverableTasks(
        templateId,
        deliverableTaskDispatchRepository::findByTemplateId,
        deliverableTaskDispatchRepository::deleteDeliverableTaskDispatchTemplate,
        deliverableTaskDispatchRepository::findOrphanedTemplateTasks,
        deliverableTaskDispatchRepository::deleteByIdIn
    );

    // Process deliverable task requests
    processDeliverableTasks(
        templateId,
        deliverableTaskRequestRepository::findByTemplateId,
        deliverableTaskRequestRepository::deleteDeliverableTaskRequestTemplate,
        deliverableTaskRequestRepository::findOrphanedTemplateTasks,
        deliverableTaskRequestRepository::deleteByIdIn
    );
    // Delete related deliverable period task instances
    deliverablePeriodTaskInstanceRepository.deleteByTemplateData_TemplateInstance_Template_Id(templateId);
  }

  /**
   * Generic method to process deliverable tasks for requests or dispatches.
   */
  @Transactional
  public void processDeliverableTasks(
      Long templateId,
      Function<Long, List<Long>> findConcernedTasks,
      Consumer<Long> deleteTemplateTasks,
      Function<List<Long>, List<Long>> findOrphanedTasks,
      Consumer<List<Long>> deleteOrphanedTasks
  ) {
    List<Long> concernedTaskIds = findConcernedTasks.apply(templateId);
    deleteTemplateTasks.accept(templateId);

    if (!concernedTaskIds.isEmpty()) {
      List<Long> orphanedTaskIds = findOrphanedTasks.apply(concernedTaskIds);
      if (!orphanedTaskIds.isEmpty()) {
        deleteOrphanedTasks.accept(orphanedTaskIds);
      }
    }
  }


  private void deleteRelatedMetricTemplateInstances(Template template, SpecificMetricMeta meta) {
    List<MetricTemplateInstance> metricTemplateInstanceList = metricTemplateInstanceRepository.findByTemplate(
        template);
    metricTemplateInstanceRepository.deleteAll(metricTemplateInstanceList);
    List<MetricTemplateInstanceReview> reviewList = metricTemplateInstanceReviewRepository.findAllByMetricTemplateInstanceIn(
        metricTemplateInstanceList);
    metricTemplateInstanceReviewRepository.deleteAll(reviewList);
  }

  @Transactional
  public void deleteMeta(SpecificMetricMeta meta) {
    Company company = companyRepository.findBySpecificMetricMetaListContains(meta);
    if (company != null) {
      company.getSpecificMetricMetaList()
          .removeIf(specificMetricMeta -> specificMetricMeta.getId().equals(meta.getId()));
    }
    specificMetricMetaRepository.delete(meta);
  }


  @Transactional
  public void deleteCatalog(SpecificMetricMeta meta) {
    metricSectionRepository.delete(meta.getMetricSection());
    metricSectionRepository.deleteAll(meta.getMetricSection().getSubSections());
    List<Metric> metricList = new ArrayList<>();
    MetricSection metricSection = meta.getMetricSection();
    for (MetricSection subSection : metricSection.getSubSections()) {
      metricList.addAll(subSection.getMetrics());
    }
    metricRepository.deleteAll(metricList);
  }

  @Override
  public Map<String, List<MetricValueDto>> getAllTemplatesMetrics() {
    Map<String, List<MetricValueDto>> metricsByTemplate = new HashMap<>();
    List<Template> templates = templateRepository.findAllBySpecificMetricMetaIsNull();
    for (Template template : templates) {
      metricsByTemplate.put(template.getName(),
          metricUtilsService.extractMetricsByTemplate(template.getId()));
    }
    return metricsByTemplate;
  }

  @Override
  @Transactional
  public List<MetricValueDto> addMetricToTemplateFromExcelLike(MetricsSchemaInjection request) {
    List<MetricValueDto> result = new ArrayList<>();
    Template template = templateRepository.findFirstByName(
        request.getTemplateGroupPair().getTemplate());
    TemplateInstance templateInstance = templateInstanceRepository.findFirstByTemplateIdOrderByCreationTimeDesc(template.getId());
    JSONObject representationObject = new JSONObject(templateInstance.getRepresentation());
    JSONArray containers = representationObject.getJSONArray("components");
    for (int i = 0; i < containers.length(); i++) {
      String groupTitle = containers.getJSONObject(i).getString("label");
      if (request.getTemplateGroupPair().getGroup().equals(groupTitle)) {
        JSONArray fieldsetComponents = containers.getJSONObject(i).getJSONArray("components");
        request.getMetricsSchema().forEach(s -> {
          JSONObject metric = new JSONObject(s);
          fieldsetComponents.put(metric);
          MetricValueDto info = new MetricValueDto();
          info.setKey(metric.getString("key"));
          if (metric.has("isPercentage")) {
            info.setPercentage("true".equals(metric.getString("isPercentage")));
          }
          info.setGroup(request.getTemplateGroupPair().getGroup());
          info.setLabel(metric.getString("label"));
          info.setTemplate(request.getTemplateGroupPair().getTemplate());
          boolean hasFormula = false;
          if (metric.has("properties") && metric.getJSONObject("properties").has("hasFormula")) {
            hasFormula = metric.getJSONObject("properties").getBoolean("hasFormula");
          }
          info.setHasFormula(hasFormula);
          result.add(info);
        });
        break;
      }
    }
    templateInstance.setRepresentation(representationObject.toString());
    return result;
  }

  @SuppressWarnings("Duplicates")
  @Override
  public List<MetricValueDto> getDecimalMetricsByTemplate(Long templateInstanceId) {
    List<MetricValueDto> result = new ArrayList<>();
    TemplateInstance templateInstance = templateInstanceRepository.findFirstByTemplateIdOrderByCreationTimeDesc(templateInstanceId);
    JSONObject schema = new JSONObject(templateInstance.getRepresentation());
    JSONArray components = schema.getJSONArray("components");
    for (int i = 0; i < components.length(); i++) {
      JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fieldsetComponents.length(); j++) {
        boolean isNotDECIMAL = !MetricReportingFormatEnum.valueOf(fieldsetComponents.getJSONObject(j).getString("type"))
            .equals(MetricReportingFormatEnum.DECIMAL);
        if (isNotDECIMAL) {
          continue;
        }
        MetricValueDto metric = new MetricValueDto(fieldsetComponents.getJSONObject(j).getString("label"), null,
            fieldsetComponents.getJSONObject(j).getString("key"),
            MetricReportingFormatEnum.valueOf(fieldsetComponents.getJSONObject(j).getString("type")));
        metric.setTemplate(templateInstance.getTemplate().getName());
        metric.setGroup(components.getJSONObject(i).getString("label"));
        result.add(metric);
      }
    }
    return result;
  }
}
