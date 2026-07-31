package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealMetricInfoDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deliverable.MetricRepository;
import com.africinvest.erp.repository.deliverable.TemplateDataRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.repository.userManagement.CompanyProfileRepository;
import com.africinvest.erp.service.Deliverables.ICompanyMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricExchangeRateService;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricValueUtilsService;
import com.africinvest.utils.IdentifierComparator;
import java.util.*;
import lombok.AllArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CompanyMetricUtilsServiceImpl implements ICompanyMetricUtilsService {

  private static final String SUMMARY_FIELD = "visible";
  private final DealRepository dealRepository;
  private final CompanyProfileRepository companyProfileRepository;
  private final TemplateDataRepository templateDataRepository;
  private final IMetricExchangeRateService metricExchangeRateService;
  private final TemplateInstanceRepository templateInstanceRepository;
  private final MetricRepository metricRepository;
  private final OrderedParameterRepository orderedParameterRepository;
  private final IMetricValueUtilsService metricValueUtilsService;
  @Lazy
  private final IMetricUtilsService metricUtilsService;


  @Override
  public ResultListWrapper<CompanyProfile> findProfileByCompany(Company company) {
    Long companyId = company.getId();
    List<Long> officeIds = new ArrayList<>();
    List<Long> locationIds = new ArrayList<>();
    boolean fundExist = false;
    boolean sectorExist = false;
    boolean officeExist = false;
    boolean locationExist = false;
    if (company.getOffice() != null) {
      officeIds.add(company.getOffice().getId());
    }
    if (company.getFullAddress() != null && company.getFullAddress().getCountry() != null) {
      locationIds.add(company.getFullAddress().getCountry().getId());
    }
    List<Long> sectorIds =
        company.getSectors() != null ? company.getSectors().stream().map(GICS::getId).collect(toList()) : new ArrayList<>();
    List<Fund> fundList = dealRepository.findAllDealFirstInvestmentByCompanyId(companyId);
    List<Long> fundsIds = fundList.stream().map(Fund::getId).collect(toList());

    ResultListWrapper<CompanyProfile> profiles = new ResultListWrapper<CompanyProfile>(0L,
        new ArrayList<CompanyProfile>());
    List<CompanyProfile> profiles0 = new ArrayList<>();

    if (company.getFullAddress() != null && company.getFullAddress().getCountry() != null) {
      profiles0 = companyProfileRepository.findAllByRegion(company.getFullAddress().getCountry());
    }

    for (CompanyProfile profile : profiles0) {
      fundExist = hasFund(profile, fundList);
      sectorExist = hasSector(profile, company.getSectors());
      officeExist = hasOffice(profile, company.getOffice());
      if (officeExist && sectorExist && fundExist) {
        profiles.getResults().add(profile);
      }
    }

    if (officeIds.size() != 0) {
      ResultListWrapper<CompanyProfile> profiles1 = companyProfileRepository.findProfileByCompany(new ArrayList<Long>(), officeIds,
          new ArrayList<Long>(), new ArrayList<Long>());

      for (CompanyProfile profile : profiles1.getResults()) {
        fundExist = hasFund(profile, fundList);
        sectorExist = hasSector(profile, company.getSectors());
        locationExist = hasAddressCountry(profile, company.getFullAddress());
        if (locationExist && sectorExist && fundExist) {
          profiles.getResults().add(profile);
        }
      }
    }

    if (sectorIds.size() != 0) {
      ResultListWrapper<CompanyProfile> profiles2 = companyProfileRepository.findProfileByCompany(new ArrayList<Long>(),
          new ArrayList<Long>(),
          sectorIds, new ArrayList<Long>());
      for (CompanyProfile profile : profiles2.getResults()) {
        fundExist = hasFund(profile, fundList);
        officeExist = hasOffice(profile, company.getOffice());
        locationExist = hasAddressCountry(profile, company.getFullAddress());
        if (locationExist && officeExist && fundExist) {
          profiles.getResults().add(profile);
        }
      }
    }
    if (fundsIds.size() != 0) {
      ResultListWrapper<CompanyProfile> profiles3 = companyProfileRepository.findProfileByCompany(new ArrayList<Long>(),
          new ArrayList<Long>(),
          new ArrayList<Long>(), fundsIds);
      for (CompanyProfile profile : profiles3.getResults()) {
        sectorExist = hasSector(profile, company.getSectors());
        officeExist = hasOffice(profile, company.getOffice());
        locationExist = hasAddressCountry(profile, company.getFullAddress());
        if (locationExist && officeExist && sectorExist) {
          profiles.getResults().add(profile);
        }
      }
    }
    profiles.setCount(Long.valueOf(profiles.getResults().size()));
    return profiles;
  }

  private boolean hasAddressCountry(CompanyProfile profile, Address fullAddress) {
    boolean locationExist = false;
    if (profile.getCountries().size() != 0 && fullAddress.getCountry() != null) {
      for (Location location : profile.getCountries()) {
        if (location.getId() == fullAddress.getCountry().getId()) {
          locationExist = true;
          break;
        }
      }
    } else {
      locationExist = true;
    }
    return locationExist;
  }

  private boolean hasOffice(CompanyProfile profile, Office office) {
    boolean officeExist = false;
    if (profile.getOffice() != null) {
      if (office != null && profile.getOffice().getId() == office
          .getId()) {
        officeExist = true;
      }
    } else {
      officeExist = true;
    }
    return officeExist;
  }

  private boolean hasSector(CompanyProfile profile, List<GICS> sectors) {
    boolean sectorExist = false;
    if (profile.getSectors().size() != 0) {
      for (GICS sector : sectors) {
        if (profile.getSectors().contains(sector)) {
          sectorExist = true;
          break;
        }
      }
    } else {
      sectorExist = true;
    }
    return sectorExist;
  }

  private boolean hasFund(CompanyProfile profile, List<Fund> fundList) {
    boolean fundExist = false;
    if (profile.getFunds().size() != 0) {
      for (Fund fund : fundList) {
        if (profile.getFunds().contains(fund)) {
          fundExist = true;
          break;
        }
      }
    } else {
      fundExist = true;
    }
    return fundExist;
  }

  @Override
  public Map<String, List<MetricValueDto>> getCompanyMetricsIfSortedFalse(
      MetricConfigurationDto companyMetricConfiguration, Integer numberOfColumns,
      Map<String, List<MetricValueDto>> map, List<Long> templateIds, List<String> identifiers, QuestAppTypeEnum modeType) {
    if (numberOfColumns != null && map.size() > numberOfColumns) {
      List<String> keys = new ArrayList<>(map.keySet());
      keys = keys.subList(numberOfColumns, keys.size());
      for (String key : keys) {
        map.remove(key);
      }
    }
    if (!templateIds.isEmpty()) {
      map.put("", new ArrayList<MetricValueDto>());
      for (Long templateId : templateIds) {
        TemplateInstance lastTemplateInstance = templateInstanceRepository
            .findFirstByTemplateIdOrderByCreationTimeDesc(templateId);
        if (lastTemplateInstance != null && lastTemplateInstance.getRepresentation() != null) {
          JSONObject schema = new JSONObject(lastTemplateInstance.getRepresentation());
          JSONArray components = schema.getJSONArray("components");
          for (int i = 0; i < components.length(); i++) {
            JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
            for (int j = 0; j < fieldsetComponents.length(); j++) {
              if (fieldsetComponents.getJSONObject(j).optBoolean(SUMMARY_FIELD, false)) {
                if (isVisbleFieldset(modeType, fieldsetComponents.getJSONObject(j))) {
                  MetricValueDto metric = new MetricValueDto(
                      fieldsetComponents.getJSONObject(j).getString("label"), null,
                      fieldsetComponents.getJSONObject(j).getString("key"), MetricReportingFormatEnum
                      .valueOf(fieldsetComponents.getJSONObject(j).getString("type")));
                  metric.setTemplate(lastTemplateInstance.getTemplate().getName());
                  metric.setCategory(lastTemplateInstance.getTemplate().getCategoryParam().getValue());
                  metric.setGroup(components.getJSONObject(i).getString("label"));
                  if (fieldsetComponents.getJSONObject(j).has("data")) {
                    Metric metDef = metricRepository.findById(
                            fieldsetComponents.getJSONObject(j).getJSONObject("data").getLong("id"))
                        .orElse(null);
                    metric.setDefinitions(metDef.getDefinitions());
                    metric.setLabel(metDef.getName());
                  }
                  map.get("").add(metric);
                }
              }
            }
          }
        }
      }
    }
    if (identifiers.size() == 0 && map.size() != 0 && companyMetricConfiguration.getId() != null) {
      Map<String, List<MetricValueDto>> mapDefault = new LinkedHashMap<String, List<MetricValueDto>>();
      mapDefault.put("", map.get(map.keySet().toArray()[0]));
      return mapDefault;
    }
    return map;
  }

  @Override
  public Map<String, List<MetricValueDto>> deleteUnselectedItems(
      Map<String, List<MetricValueDto>> map,
      List<UnselectedMetricsDto> unselectedMetrics, List<UnselectedGroupDto> unselectedGroups) {
    Map<String, List<MetricValueDto>> result = new LinkedHashMap<>();
    map.forEach((s, metricValueDtos) -> {
      List<MetricValueDto> filtered = metricValueDtos.stream()
          .filter(metricValueDto -> unselectedMetrics.stream().noneMatch(
              unselectedMetricsDto -> unselectedMetricsDto.getKey()
                  .equals(metricValueDto.getKey())))
          .collect(toList());
      filtered = filtered.stream().filter(metricValueDto -> unselectedGroups.stream().noneMatch(
              unselectedMetricsDto -> unselectedMetricsDto.getGroupLabel()
                  .equals(metricValueDto.getGroup())))
          .collect(toList());
      result.put(s, filtered);
    });
    return result;
  }

  @SuppressWarnings("Duplicates")
  @Override
  public Map<String, List<MetricValueDto>> getCompanyMetricsIfSortedTrue(
      MetricConfigurationDto companyMetricConfiguration, Integer numberOfColumns,
      Map<String, List<MetricValueDto>> map, List<Long> templateIds, List<String> identifiers, QuestAppTypeEnum modeType) {
    List<String> identifiersMapKeys = new ArrayList<String>(map.keySet());
    if (identifiersMapKeys.size() > 1) {
      identifiersMapKeys.sort(
          Collections.reverseOrder(new IdentifierComparator(orderedParameterRepository)));
    }
    Map<String, List<MetricValueDto>> sortedMap = new LinkedHashMap<String, List<MetricValueDto>>();
    for (String key : identifiersMapKeys) {
      if (numberOfColumns != null && identifiersMapKeys.size() > numberOfColumns) {
        if (sortedMap.size() < numberOfColumns) {
          sortedMap.put(key, map.get(key));
        } else {
          break;
        }
      } else {
        sortedMap.put(key, map.get(key));
      }
    }
    if (!templateIds.isEmpty()) {
      sortedMap.put("", new ArrayList<MetricValueDto>());
      for (Long templateId : templateIds) {
        TemplateInstance lastTemplateInstance = templateInstanceRepository
            .findFirstByTemplateIdOrderByCreationTimeDesc(templateId);
        if (lastTemplateInstance != null && lastTemplateInstance.getRepresentation() != null) {
          JSONObject schema = new JSONObject(lastTemplateInstance.getRepresentation());
          JSONArray components = schema.getJSONArray("components");
          for (int i = 0; i < components.length(); i++) {
            JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
            for (int j = 0; j < fieldsetComponents.length(); j++) {
              if (fieldsetComponents.getJSONObject(j).optBoolean(SUMMARY_FIELD, false)) {
                if (isVisbleFieldset(modeType, fieldsetComponents.getJSONObject(j))) {
                  MetricValueDto metric = new MetricValueDto(
                      fieldsetComponents.getJSONObject(j).getString("label"), null,
                      fieldsetComponents.getJSONObject(j).getString("key"), MetricReportingFormatEnum
                      .valueOf(fieldsetComponents.getJSONObject(j).getString("type")));
                  metric.setTemplate(lastTemplateInstance.getTemplate().getName());
                  metric.setCategory(lastTemplateInstance.getTemplate().getCategoryParam().getValue());
                  metric.setGroup(components.getJSONObject(i).getString("label"));
                  if (fieldsetComponents.getJSONObject(j).has("data")) {
                    Metric metDef = metricRepository.findById(
                            fieldsetComponents.getJSONObject(j).getJSONObject("data").getLong("id"))
                        .orElse(null);
                    metric.setDefinitions(metDef.getDefinitions());
                    metric.setLabel(metDef.getName());
                  }
                  boolean hasFormula = false;
                  if (fieldsetComponents.getJSONObject(j).has("properties") && fieldsetComponents.getJSONObject(j)
                      .getJSONObject("properties").has("hasFormula")) {
                    hasFormula = fieldsetComponents.getJSONObject(j).getJSONObject("properties").getBoolean("hasFormula");
                  }
                  metric.setHasFormula(hasFormula);
                  sortedMap.get("").add(metric);
                }
              }
            }
          }
        }
      }
    }
    if (identifiers.size() == 0 && sortedMap.size() != 0
        && companyMetricConfiguration.getId() != null) {
      Map<String, List<MetricValueDto>> sortedMapDefault = new LinkedHashMap<String, List<MetricValueDto>>();
      sortedMapDefault.put("", sortedMap.get(sortedMap.keySet().toArray()[0]));
      return sortedMapDefault;
    }
    return sortedMap;
  }

  //GET METRICS BY COMPANY + DATE
  @SuppressWarnings("Duplicates")
  @Override
  public Map<String, List<MetricValueDto>> generateCompanyRelatedMetricsMap(
      List<MetricTemplateInstance> metricTemplateInstances,
      boolean adaptable, String visibilityField,
      QuestAppTypeEnum modeType, Date entreeDate, DealMetricInfoDto dealMetricInfo) {
    Map<String, List<MetricValueDto>> map = new HashMap<String, List<MetricValueDto>>();
    //For every Period (Every Column of excelLikeTable)
    for (MetricTemplateInstance metricTemplateInstance : metricTemplateInstances) {
      map.putIfAbsent(metricTemplateInstance.getPeriod().getIdentifier(),
          new ArrayList<>());
      TemplateInstance lastTemplateInstance = templateInstanceRepository
          .findFirstByTemplateIdOrderByCreationTimeDesc(
              metricTemplateInstance.getTemplate().getId());
      MetricTemplateInstanceData instanceData = metricUtilsService.extractLastData(metricTemplateInstance,
          entreeDate);
      TemplateData templateData = instanceData.getTemplateData();
      if (templateData == null) {
        templateData = new TemplateData();
        templateDataRepository.save(templateData);
        if (instanceData.getMetricTemplateInstanceId() != null) {
          templateData.setTemplateInstance(metricTemplateInstance.getTemplateInstance());
          metricTemplateInstance.setTemplateData(templateData);
        }
      }
      JSONObject submission = new JSONObject();
      if (templateData.getSubmission() != null) {
        submission = new JSONObject(templateData.getSubmission());
      }
      TemplateInstance templateInstance = metricTemplateInstance.getTemplateInstance();
      JSONObject schema = new JSONObject(templateInstance.getRepresentation());
      JSONArray components = schema.getJSONArray("components");
      //Get Forex Rate for decimals with currency
      MetricForexRateInfoDto forexRateInfo = metricExchangeRateService.getForexRateInfo(
          dealMetricInfo, metricTemplateInstance.getPeriod(), true);
      if (lastTemplateInstance.getId().equals(templateInstance.getId())) {
        for (int i = 0; i < components.length(); i++) {
          JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
          for (int j = 0; j < fieldsetComponents.length(); j++) {
            if (isVisbleFieldset(modeType, fieldsetComponents.getJSONObject(j))) {
              if (fieldsetComponents.getJSONObject(j).optBoolean(visibilityField, false)) {
                MetricValueDto metric = getMetricValueDto(metricTemplateInstance.getTemplate(), submission, fieldsetComponents, j,
                    forexRateInfo, templateData, components, i, instanceData);
                map.get(metricTemplateInstance.getPeriod().getIdentifier()).add(metric);
              }
            }
          }
        }
      } else {
        if (adaptable) {
          Map<String, String> labelByKey = new HashMap<String, String>();
          Map<String, String> groupByKey = new HashMap<String, String>();
          JSONObject lastSchema = new JSONObject(lastTemplateInstance.getRepresentation());
          JSONArray lastComponents = lastSchema.getJSONArray("components");
          for (int i = 0; i < lastComponents.length(); i++) {
            JSONArray fieldsetComponents = lastComponents.getJSONObject(i)
                .getJSONArray("components");
            for (int j = 0; j < fieldsetComponents.length(); j++) {
              if (isVisbleFieldset(modeType, fieldsetComponents.getJSONObject(j))) {
                metricUtilsService.addMetricElementToBothMaps(visibilityField, labelByKey, groupByKey,
                    lastComponents,
                    i, fieldsetComponents, j);
              }
            }
          }
          for (int i = 0; i < components.length(); i++) {
            JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
            for (int j = 0; j < fieldsetComponents.length(); j++) {
              if (labelByKey.keySet().contains(fieldsetComponents.getJSONObject(j).get("key"))) {
                if (isVisbleFieldset(modeType, fieldsetComponents.getJSONObject(j))) {
                  MetricValueDto metric = getAdaptableMetricValueDto(metricTemplateInstance.getTemplate(), submission, fieldsetComponents,
                      j, labelByKey, forexRateInfo, templateData, groupByKey);
                  map.get(metricTemplateInstance.getPeriod().getIdentifier()).add(metric);
                }
              }
            }
          }
        }
      }
    }
    return map;
  }


  @Override
  public Map<String, List<MetricValueDto>> generateCompanyRelatedMetricsMapFromPeriodTaskInstance(
      List<DeliverablePeriodTaskInstance> deliverablePeriodTaskInstances, boolean adaptable,
      String visibiltyField, Set<Long> templateIds) {
    Map<String, List<MetricValueDto>> map = new HashMap<String, List<MetricValueDto>>();
    for (DeliverablePeriodTaskInstance deliverablePeriodTaskInstance : deliverablePeriodTaskInstances) {
      if (templateIds.contains(
          deliverablePeriodTaskInstance.getTemplateData().getTemplateInstance().getTemplate().getId())) {
        map.putIfAbsent(deliverablePeriodTaskInstance.getPeriodIdentifier().getScenarioPeriod().getIdentifier(),
            new ArrayList<MetricValueDto>());

        TemplateInstance lastTemplateInstance = templateInstanceRepository.findFirstByTemplateIdOrderByCreationTimeDesc(
            deliverablePeriodTaskInstance.getTemplateData().getTemplateInstance().getTemplate().getId());
        TemplateData templateData = deliverablePeriodTaskInstance.getTemplateData();
        JSONObject dataSchema = new JSONObject(templateData.getSubmission());
        TemplateInstance templateInstance = deliverablePeriodTaskInstance.getTemplateData()
            .getTemplateInstance();
        JSONObject schema = new JSONObject(templateInstance.getRepresentation());
        JSONArray components = schema.getJSONArray("components");
        if (lastTemplateInstance.getId().equals(templateInstance.getId())) {
          for (int i = 0; i < components.length(); i++) {
            JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
            for (int j = 0; j < fieldsetComponents.length(); j++) {
              if (fieldsetComponents.getJSONObject(j).optBoolean(visibiltyField, false)
                  && fieldsetComponents.getJSONObject(j).has("companyPortal")
                  && fieldsetComponents.getJSONObject(j).getJSONObject("companyPortal").optBoolean("visible", false)) {
                Template template = deliverablePeriodTaskInstance.getTemplateData().getTemplateInstance().getTemplate();
                MetricValueDto metric = getMetricValueDto(dataSchema, fieldsetComponents, j, templateData, template,
                    components, i, null);
                map.get(deliverablePeriodTaskInstance.getPeriodIdentifier().getScenarioPeriod()
                    .getIdentifier()).add(metric);
              }
            }
          }
        } else {
          if (adaptable == true) {
            Map<String, String> labelByKey = new HashMap<String, String>();
            Map<String, String> groupByKey = new HashMap<String, String>();
            JSONObject lastSchema = new JSONObject(lastTemplateInstance.getRepresentation());
            JSONArray lastComponents = lastSchema.getJSONArray("components");
            for (int i = 0; i < lastComponents.length(); i++) {
              JSONArray fieldsetComponents = lastComponents.getJSONObject(i)
                  .getJSONArray("components");
              for (int j = 0; j < fieldsetComponents.length(); j++) {
                if (fieldsetComponents.getJSONObject(j).has("companyPortal")
                    && fieldsetComponents.getJSONObject(j).getJSONObject("companyPortal").optBoolean("visible", false)) {
                  metricUtilsService.addMetricElementToBothMaps(visibiltyField, labelByKey, groupByKey, lastComponents,
                      i,
                      fieldsetComponents, j);
                }
              }
            }
            for (int i = 0; i < components.length(); i++) {
              JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
              for (int j = 0; j < fieldsetComponents.length(); j++) {
                if (labelByKey.keySet().contains(fieldsetComponents.getJSONObject(j).get("key"))) {
                  MetricValueDto metric = getAdaptableMetricValueDto(deliverablePeriodTaskInstance.getTemplateData().getTemplateInstance()
                      .getTemplate(), dataSchema, fieldsetComponents, j, labelByKey, templateData, groupByKey, null);
                  map.get(deliverablePeriodTaskInstance.getPeriodIdentifier().getScenarioPeriod()
                      .getIdentifier()).add(metric);
                }
              }
            }
          }
        }
      }
    }
    return map;
  }

  public MetricValueDto getAdaptableMetricValueDto(Template template, JSONObject dataSchema,
      JSONArray fieldsetComponents, int j, Map<String, String> labelByKey, TemplateData templateData, Map<String, String> groupByKey,
      MetricForexRateInfoDto forexRateInfo) {
    MetricValueDto metric = metricValueUtilsService.extractMetric(dataSchema,
        fieldsetComponents.getJSONObject(j), labelByKey, true, forexRateInfo);
    metric.setTemplateDataId(templateData.getId());
    metric.setTemplate(template.getName());
    metric.setGroup(groupByKey.get(fieldsetComponents.getJSONObject(j).get("key")));
    return metric;
  }

  public MetricValueDto getAdaptableMetricValueDto(Template template, JSONObject submission,
      JSONArray fieldsetComponents, int j, Map<String, String> labelByKey, MetricForexRateInfoDto forexRateInfo, TemplateData templateData,
      Map<String, String> groupByKey) {
    MetricValueDto metric = getAdaptableMetricValueDto(template, submission, fieldsetComponents, j, labelByKey, forexRateInfo, templateData,
        groupByKey);
    metric.setCategory(template.getCategoryParam().getValue());
    return metric;
  }

  public MetricValueDto getMetricValueDto(JSONObject dataSchema, JSONArray fieldsetComponents, int j, TemplateData templateData,
      Template template, JSONArray components, int i, MetricForexRateInfoDto forexRateInfo) {
    MetricValueDto metric = metricValueUtilsService.extractMetric(dataSchema,
        fieldsetComponents.getJSONObject(j),
        null, false, forexRateInfo);
    metric.setTemplateDataId(templateData.getId());
    metric.setTemplate(template.getName());
    metric.setGroup(components.getJSONObject(i).getString("label"));
    return metric;
  }


  public MetricValueDto getMetricValueDto(Template template, JSONObject submission,
      JSONArray fieldsetComponents, int j, MetricForexRateInfoDto forexRateInfo, TemplateData templateData, JSONArray components, int i,
      MetricTemplateInstanceData instanceData) {
    MetricValueDto metric = getMetricValueDto(submission, fieldsetComponents, j, templateData, template, components, i, forexRateInfo);

    metric.setCategory(template.getCategoryParam().getValue());
    if (instanceData.getReviewId() != null) {
      metric.setReviewId(instanceData.getReviewId());
    } else if (instanceData.getMetricTemplateInstanceId() != null) {
      metric.setMetricTemplateInstanceId(instanceData.getMetricTemplateInstanceId());
    }
    metric.setDate(instanceData.getSourceDate());
    return metric;
  }


  private boolean isVisbleFieldset(QuestAppTypeEnum modeType, JSONObject fieldset) {
    switch (modeType) {
      case INVESTOR -> {
        return fieldset.has("investor") && fieldset.getJSONObject("investor").optBoolean("visible", false);
      }
      case COMPANY -> {
        return fieldset.has("companyPortal") && fieldset.getJSONObject("companyPortal").optBoolean("visible", false);
      }
      default -> {
        return true;
      }
    }
  }

}
