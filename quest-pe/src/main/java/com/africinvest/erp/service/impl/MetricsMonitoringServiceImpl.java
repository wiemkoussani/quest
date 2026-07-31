package com.africinvest.erp.service.impl;

import com.africinvest.erp.dto.*;
import com.africinvest.erp.enumerations.MetricAggregationGroupByEnum;
import com.africinvest.erp.enumerations.MetricAggregationOperatorEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricsMonitoringService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service
public class MetricsMonitoringServiceImpl implements IMetricsMonitoringService {

  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;

  private final IMetricUtilsService metricUtilsService;

  private final CompanyRepository companyRepository;

  public MetricsMonitoringServiceImpl(
      MetricTemplateInstanceRepository metricTemplateInstanceRepository,
      IMetricUtilsService metricUtilsService, CompanyRepository companyRepository) {
    this.metricTemplateInstanceRepository = metricTemplateInstanceRepository;
    this.metricUtilsService = metricUtilsService;
    this.companyRepository = companyRepository;
  }

  private String getCriteriaLabel(MetricAggregationGroupByEnum criteria) {
    switch (criteria) {
      case SECTOR:
        return "Sector";
      case OFFICE_IN_CHARGE:
        return "Office in charge";
      case REGION:
        return "Region";
      case FUND:
        return "Fund";
      case INTERNAL_SECTOR:
        return "Internal Sector";
      default:
        return "";
    }
  }

  @Override
  public List<MetricsAggregationDto> getAggregationTable(MetricAggregationRequest request) {
    Map<Long, List<String>> companyIdToCriteriaList = new HashMap<>();
    List<MetricCompanyTemplateInstance> queryResult = new ArrayList<>();
    boolean isAllCompaniesIncluded =
        request.getSelectedCompany().getSelected().isEmpty() && request.getSelectedCompany()
            .getUnselected().isEmpty();
    if (criteriaIsCollectionValuedAssociation(request)) {
      List<LongStringPair> companyCriteriaPairList = getCompanyCriteriaPairList(request);
      companyCriteriaPairList.forEach(pair -> {
        if (pair.getString() == null) {
          pair.setString("Has No ".concat(this.getCriteriaLabel(request.getGroupBy())));
        }
        companyIdToCriteriaList.computeIfAbsent(pair.getALong(), k -> new ArrayList<>());
        companyIdToCriteriaList.get(pair.getALong()).add(pair.getString());
      });
      queryResult = findBySelectedPeriodAndSelectedMetrics(request, queryResult,
          isAllCompaniesIncluded);
      for (MetricCompanyTemplateInstance metric : queryResult) {
        setCollectionValuedAssociationToQueryResult(companyIdToCriteriaList, metric, request);
      }
    } else {
      queryResult = findSingleValuedAssociations(request, queryResult, isAllCompaniesIncluded);
    }
    // group order: criteria -> company -> identifier -> template
    List<MetricsAggregationDto> groups = convertToMetricsAggregationDtoList(request, queryResult);
    applyAggregation(groups, request.getOperator());
    return groups;
  }

  private List<MetricCompanyTemplateInstance> findSingleValuedAssociations(
      MetricAggregationRequest request, List<MetricCompanyTemplateInstance> queryResult,
      boolean isAllCompaniesIncluded) {
    if (isAllCompaniesIncluded) {
      queryResult = metricTemplateInstanceRepository.findSingleValuedAssociationsBySelectedPeriodAndSelectedMetrics(
          request.getSelectedPeriodMetric().getSelectedPeriods(),
          request.getSelectedPeriodMetric().getSelectedMetrics().stream()
              .map(MetricInfo::getTemplate).collect(Collectors.toList()));
    } else if (!request.getSelectedCompany().getSelected().isEmpty()) {
      queryResult = metricTemplateInstanceRepository.findSingleValuedAssociationsBySelectedPeriodAndSelectedMetricsAndCompaniesIn(
          request.getSelectedPeriodMetric().getSelectedPeriods(),
          request.getSelectedPeriodMetric().getSelectedMetrics().stream()
              .map(MetricInfo::getTemplate).collect(Collectors.toList()),
          request.getSelectedCompany().getSelected());
    } else if (!request.getSelectedCompany().getUnselected().isEmpty()) {
      queryResult = metricTemplateInstanceRepository.findSingleValuedAssociationsBySelectedPeriodAndSelectedMetricsAndCompaniesNotIn(
          request.getSelectedPeriodMetric().getSelectedPeriods(),
          request.getSelectedPeriodMetric().getSelectedMetrics().stream()
              .map(MetricInfo::getTemplate).collect(Collectors.toList()),
          request.getSelectedCompany().getSelected());
    }
    return queryResult;
  }

  private List<MetricCompanyTemplateInstance> findBySelectedPeriodAndSelectedMetrics(
      MetricAggregationRequest request, List<MetricCompanyTemplateInstance> queryResult,
      boolean isAllCompaniesIncluded) {
    if (isAllCompaniesIncluded) {
      queryResult = metricTemplateInstanceRepository.findBySelectedPeriodAndSelectedMetrics(
          request.getSelectedPeriodMetric().getSelectedPeriods(),
          request.getSelectedPeriodMetric().getSelectedMetrics().stream()
              .map(MetricInfo::getTemplate).collect(Collectors.toList()));
    } else if (!request.getSelectedCompany().getSelected().isEmpty()) {
      queryResult = metricTemplateInstanceRepository.findBySelectedPeriodAndSelectedMetricsAndCompaniesIn(
          request.getSelectedPeriodMetric().getSelectedPeriods(),
          request.getSelectedPeriodMetric().getSelectedMetrics().stream()
              .map(MetricInfo::getTemplate).collect(Collectors.toList()),
          request.getSelectedCompany().getSelected());
    } else if (!request.getSelectedCompany().getUnselected().isEmpty()) {
      queryResult = metricTemplateInstanceRepository.findBySelectedPeriodAndSelectedMetricsAndCompaniesNotIn(
          request.getSelectedPeriodMetric().getSelectedPeriods(),
          request.getSelectedPeriodMetric().getSelectedMetrics().stream()
              .map(MetricInfo::getTemplate).collect(Collectors.toList()),
          request.getSelectedCompany().getSelected());
    }
    return queryResult;
  }

  private void setCollectionValuedAssociationToQueryResult(
      Map<Long, List<String>> companyIdToCriteriaList, MetricCompanyTemplateInstance metric,
      MetricAggregationRequest request) {
    if (request.getGroupBy().equals(MetricAggregationGroupByEnum.SECTOR)) {
      metric.setSectors(companyIdToCriteriaList.get(metric.getCompanyId()));
    }
    if (request.getGroupBy().equals(MetricAggregationGroupByEnum.FUND)) {
      metric.setFunds(companyIdToCriteriaList.get(metric.getCompanyId()));
    }
  }

  private boolean criteriaIsCollectionValuedAssociation(MetricAggregationRequest request) {
    return request.getGroupBy().equals(MetricAggregationGroupByEnum.SECTOR) ||
        request.getGroupBy().equals(MetricAggregationGroupByEnum.FUND);
  }

  private List<LongStringPair> getCompanyCriteriaPairList(MetricAggregationRequest request) {
    List<LongStringPair> companyCriteriaPairList = new ArrayList<>();
    if (request.getGroupBy().equals(MetricAggregationGroupByEnum.SECTOR)) {
      companyCriteriaPairList = companyRepository.findAllJoinFetchSectors();
    }
    if (request.getGroupBy().equals(MetricAggregationGroupByEnum.FUND)) {
      companyCriteriaPairList = companyRepository.findAllJoinFetchFunds();
    }
    return companyCriteriaPairList;
  }

  private void applyAggregation(List<MetricsAggregationDto> groups,
      MetricAggregationOperatorEnum operator) {
    groups.forEach(group -> {
      Map<String, Map<MetricInfo, List<BigDecimal>>> colValuesMap = new HashMap<>();
      group.getCompanies().forEach(row -> {
        List<BigDecimal> rowValues = getRowValues(row);
        row.setHAggregation(applyOperator("h", "", rowValues, operator));
        updateColValuesMap(row, colValuesMap);
      });
      group.setVAggregation(applyOperator("v", colValuesMap, operator));
    });
    applyOverallAggregation(groups, operator);
  }

  private void applyOverallAggregation(List<MetricsAggregationDto> groups,
      MetricAggregationOperatorEnum operator) {
    Map<String, Map<MetricInfo, List<BigDecimal>>> colValuesMap = new HashMap<>();
    MetricsAggregationDto overallAggregationGroup = new MetricsAggregationDto();
    overallAggregationGroup.setGroupName("v");
    groups.forEach(group -> {
      updateColValuesMap(group.getVAggregation(), colValuesMap);
    });
    overallAggregationGroup.setVAggregation(applyOperator("v", colValuesMap, operator));
    groups.add(overallAggregationGroup);
  }

  private void updateColValuesMap(MetricsAggregationRow row,
      Map<String, Map<MetricInfo, List<BigDecimal>>> colValuesMap) {
    row.getPeriods().forEach(period -> {
      colValuesMap.computeIfAbsent(period.getLabel(), k -> new HashMap<>());
      Map<MetricInfo, List<BigDecimal>> metricToColValuesMap = colValuesMap.get(period.getLabel());
      period.getMetrics().forEach(metric -> {
        MetricInfo key = new MetricInfo(metric.getKey(), metric.getLabel());
        metricToColValuesMap.computeIfAbsent(key, k -> new ArrayList<>());
        if (!metric.getValue().equals("null")) {
          metricToColValuesMap.get(key).add(new BigDecimal(metric.getValue()));
        }
      });
    });
  }

  private MetricsAggregationRow applyOperator(String label,
      Map<String, Map<MetricInfo, List<BigDecimal>>> colValuesMap,
      MetricAggregationOperatorEnum operator) {
    MetricsAggregationRow result = new MetricsAggregationRow();
    result.setLabel(label);
    List<MetricsAggregationPeriod> periods = new ArrayList<>();
    for (Map.Entry<String, Map<MetricInfo, List<BigDecimal>>> periodEntry : colValuesMap.entrySet()) {
      MetricsAggregationPeriod period = new MetricsAggregationPeriod();
      period.setLabel(periodEntry.getKey());
      for (Map.Entry<MetricInfo, List<BigDecimal>> metricEntry : periodEntry.getValue()
          .entrySet()) {
        period.getMetrics().add(
            applyOperator(metricEntry.getKey().getLabel(), metricEntry.getKey().getKey(),
                metricEntry.getValue(), operator));
      }
      periods.add(period);
    }
    result.setPeriods(periods);
    result.setHAggregation(applyOperator("h", "", getRowValues(result), operator));
    return result;
  }

  private MetricsAggregationCell applyOperator(String label, String key, List<BigDecimal> rowValues,
      MetricAggregationOperatorEnum operator) {
    MetricsAggregationCell result = new MetricsAggregationCell();
    String value = "";
    result.setLabel(label);
    result.setKey(key);
    if (rowValues.isEmpty()) {
      value = "null";
    } else {
      switch (operator) {
        case AVG:
          value = applyAVG(rowValues);
          break;
        case MAX:
          value = applyMAX(rowValues);
          break;
        case MIN:
          value = applyMIN(rowValues);
          break;
        case SUM:
          value = applySUM(rowValues);
          break;
      }
    }
    result.setValue(value);
    return result;
  }

  private String applySUM(List<BigDecimal> rowValues) {
    return rowValues.stream().reduce(BigDecimal.valueOf(0), BigDecimal::add).toString();
  }

  private String applyMIN(List<BigDecimal> rowValues) {
    return rowValues.stream().reduce(rowValues.get(0), BigDecimal::min).toString();
  }

  private String applyMAX(List<BigDecimal> rowValues) {
    return rowValues.stream().reduce(BigDecimal.valueOf(0), BigDecimal::max).toString();
  }

  private String applyAVG(List<BigDecimal> rowValues) {
    BigDecimal[] totalWithCount
        = rowValues.stream()
        .filter(Objects::nonNull)
        .map(bd -> new BigDecimal[]{bd, BigDecimal.ONE})
        .reduce((a, b) -> new BigDecimal[]{a[0].add(b[0]), a[1].add(BigDecimal.ONE)})
        .get();
    BigDecimal result = totalWithCount[0].divide(totalWithCount[1], RoundingMode.HALF_UP);
    return result.toString();
  }

  private List<BigDecimal> getRowValues(MetricsAggregationRow row) {
    List<BigDecimal> result = new ArrayList<>();
    row.getPeriods().forEach(period -> {
      period.getMetrics().forEach(cell -> {
        if (!cell.getValue().equals("null")) {
          result.add(new BigDecimal(cell.getValue()));
        }
      });
    });
    return result;
  }

  private List<MetricsAggregationDto> convertToMetricsAggregationDtoList(
      MetricAggregationRequest request, List<MetricCompanyTemplateInstance> queryResult) {
    List<MetricsAggregationDto> result = new ArrayList<>();
    Map<String, List<MetricCompanyTemplateInstance>> groupedByCriteria = new TreeMap<>();
    queryResult.forEach(element -> {
      if (criteriaIsCollectionValuedAssociation(request)) {
        List<String> criteriaList = new ArrayList<>();
        switch (request.getGroupBy()) {
          case SECTOR:
            criteriaList = element.getSectors();
            break;
          case FUND:
            criteriaList = element.getFunds();
            break;
          default:
            System.out.println("Invalid groupBy value !");
        }
        criteriaList.forEach(criteria -> {
          groupedByCriteria.computeIfAbsent(criteria, key -> new ArrayList<>());
          groupedByCriteria.get(criteria).add(element);
        });
      } else {
        String criteria = "";
        switch (request.getGroupBy()) {
          case OFFICE_IN_CHARGE:
            criteria = element.getOfficeName();
            break;
          case REGION:
            criteria = element.getCountryName();
            break;
          case INTERNAL_SECTOR:
            criteria = element.getInternalSector();
            break;
          default:
            System.out.println("Invalid groupBy value !");
        }
        groupedByCriteria.computeIfAbsent(criteria, key -> new ArrayList<>());
        groupedByCriteria.get(criteria).add(element);
      }
    });
    for (Map.Entry<String, List<MetricCompanyTemplateInstance>> entry : groupedByCriteria.entrySet()) {
      MetricsAggregationDto group = new MetricsAggregationDto();
      List<MetricCompanyTemplateInstance> subResultByCriteria = entry.getValue();
      group.setGroupName(entry.getKey());
      group.setCompanies(
          createRows(subResultByCriteria, request.getSelectedPeriodMetric().getSelectedMetrics()));
      result.add(group);
    }
    return result;
  }

  private List<MetricsAggregationRow> createRows(List<MetricCompanyTemplateInstance> subResult,
      List<MetricInfo> selectedMetrics) {
    List<MetricsAggregationRow> result = new ArrayList<>();
    Map<String, List<MetricCompanyTemplateInstance>> groupedByCompany = new TreeMap<>();
    subResult.forEach(element -> {
      groupedByCompany.computeIfAbsent(element.getCompanyName(), key -> new ArrayList<>());
      groupedByCompany.get(element.getCompanyName()).add(element);
    });
    for (Map.Entry<String, List<MetricCompanyTemplateInstance>> entry : groupedByCompany.entrySet()) {
      MetricsAggregationRow row = new MetricsAggregationRow();
      List<MetricCompanyTemplateInstance> subResultByCompany = entry.getValue();
      row.setLabel(entry.getKey());
      row.setPeriods(createPeriods(subResultByCompany, selectedMetrics));
      result.add(row);
    }
    return result;
  }

  private List<MetricsAggregationPeriod> createPeriods(
      List<MetricCompanyTemplateInstance> subResultByCompany, List<MetricInfo> selectedMetrics) {
    List<MetricsAggregationPeriod> result = new ArrayList<>();
    Map<String, List<MetricCompanyTemplateInstance>> groupedByIdentifier = new TreeMap<>();
    subResultByCompany.forEach(element -> {
      groupedByIdentifier.computeIfAbsent(element.getIdentifier(), key -> new ArrayList<>());
      groupedByIdentifier.get(element.getIdentifier()).add(element);
    });
    for (Map.Entry<String, List<MetricCompanyTemplateInstance>> entry : groupedByIdentifier.entrySet()) {
      MetricsAggregationPeriod periodCellGroup = new MetricsAggregationPeriod();
      List<MetricCompanyTemplateInstance> subResultByIdentifier = entry.getValue();
      periodCellGroup.setLabel(entry.getKey());
      periodCellGroup.setMetrics(createCells(subResultByIdentifier, selectedMetrics));
      result.add(periodCellGroup);
    }
    return result;
  }

  private List<MetricsAggregationCell> createCells(List<MetricCompanyTemplateInstance> subResult,
      List<MetricInfo> selectedMetrics) {
    Map<String, List<MetricInfo>> selectedMetricsByTemplateName = createSelectedMetricsByTemplateName(
        selectedMetrics);
    List<MetricsAggregationCell> result = new ArrayList<>();
    Map<String, List<MetricCompanyTemplateInstance>> groupedByTemplate = new TreeMap<>();
    subResult.forEach(element -> {
      groupedByTemplate.computeIfAbsent(element.getTemplate(), key -> new ArrayList<>());
      groupedByTemplate.get(element.getTemplate()).add(element);
    });
    for (Map.Entry<String, List<MetricCompanyTemplateInstance>> entry : groupedByTemplate.entrySet()) {
      String templateName = entry.getKey();
      List<MetricInfo> metricInfosByTemplate = selectedMetricsByTemplateName.get(templateName);
      for (MetricCompanyTemplateInstance metricCompanyTemplateInstance : entry.getValue()) {
        for (MetricInfo metricInfo : metricInfosByTemplate) {
          MetricsAggregationCell cell = createCell(metricCompanyTemplateInstance, metricInfo);
          result.add(cell);
        }
      }
    }
    return result;
  }

  private MetricsAggregationCell createCell(
      MetricCompanyTemplateInstance metricCompanyTemplateInstance, MetricInfo metricInfo) {
    MetricsAggregationCell cell = new MetricsAggregationCell();
    cell.setLabel(metricInfo.getLabel());
    cell.setKey(metricInfo.getKey());
    JSONObject wrappedKey = new JSONObject();
    wrappedKey.put("key", metricInfo.getKey());
    cell.setValue(metricUtilsService.getDecimalValue(
        new JSONObject(metricCompanyTemplateInstance.getSubmission()), wrappedKey));
    return cell;
  }

  private Map<String, List<MetricInfo>> createSelectedMetricsByTemplateName(
      List<MetricInfo> selectedMetrics) {
    Map<String, List<MetricInfo>> result = new HashMap<>();
    selectedMetrics.forEach(metricInfo -> {
      result.computeIfAbsent(metricInfo.getTemplate(), key -> new ArrayList<>());
      result.get(metricInfo.getTemplate()).add(metricInfo);
    });
    return result;


  }

}
