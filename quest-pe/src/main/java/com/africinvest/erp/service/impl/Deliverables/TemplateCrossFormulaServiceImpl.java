package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deliverable.CrossFormula;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstanceReview;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.CrossFormulaDetails;
import com.africinvest.erp.dto.deliverables.CrossFormulaDto;
import com.africinvest.erp.dto.deliverables.CrossFormulaValueDto;
import com.africinvest.erp.dto.deliverables.CrossFormulaValueReqDto;
import com.africinvest.erp.repository.deliverable.CrossFormulaRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.repository.specification.CrossFormulaSpecification;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceSearchService;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.ITemplateCrossFormulaService;
import com.africinvest.utils.IdentifierComparator;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TemplateCrossFormulaServiceImpl implements ITemplateCrossFormulaService {


  private final TemplateMapper templateMapper;
  private final TemplateRepository templateRepository;
  private final TemplateInstanceRepository templateInstanceRepository;
  private final CrossFormulaRepository crossFormulaRepository;
  private final IMetricUtilsService metricUtilsService;
  private final IMetricTemplateInstanceSearchService metricTemplateInstanceSearchService;
  private final OrderedParameterRepository orderedParameterRepository;

  @Override
  @Transactional
  public CrossFormulaDto saveCrossFormula(CrossFormulaDto crossFormulaReq) {
    CrossFormula crossFormula = templateMapper.crossFormulaDtoToCrossFormula(crossFormulaReq);
    Template template = templateRepository.findById(crossFormulaReq.getTemplate().getId())
        .orElse(null);
    crossFormula.setTemplate(template);
    if (isEdit(crossFormula)) {
      CrossFormula persisted = crossFormulaRepository.findById(crossFormula.getId()).orElse(null);
      if (!hasSameIdentifier(persisted, crossFormula)) {
        if (persisted != null) {
          replaceIdentifierInAllTemplateInstance(persisted, crossFormula);
        }
      }
    }
    return templateMapper.crossFormulaToCrossFormulaDto(crossFormulaRepository.save(crossFormula));
  }

  private boolean hasSameIdentifier(CrossFormula crossFormula1, CrossFormula crossFormula2) {
    if (crossFormula1 == null || crossFormula2 == null) {
      return false;
    }
    return crossFormula1.getIdentifier().equals(crossFormula2.getIdentifier());
  }

  private boolean isEdit(CrossFormula crossFormula) {
    return crossFormula.getId() != null;
  }

  @Override
  public ResultListWrapper<CrossFormulaDto> getCrossFormulaPage(PageRequest pageRequest,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(Arrays.asList("identifier", "template.name", "metricName"));
    Specification<CrossFormula> specifications = Specification
        .where(new EntitySpecification<CrossFormula>(new CrossFormulaSpecification(),
            specificationConfig));
    Page<CrossFormula> retrievedCrossFormulaPage = crossFormulaRepository.findAll(specifications,
        pageRequest);
    List<CrossFormulaDto> retrievedCrossFormulaDtoList = templateMapper.
        crossFormulaListToCrossFormulaDtoList(retrievedCrossFormulaPage.getContent());
    Long count = retrievedCrossFormulaPage.getTotalElements();
    return new ResultListWrapper<>(count, retrievedCrossFormulaDtoList);
  }

  @Override
  public List<CrossFormulaDto> getCrossFormulaList() {
    List<CrossFormula> retrievedCrossFormulalist = crossFormulaRepository.findAll();
    return templateMapper.crossFormulaListToCrossFormulaDtoList(
        retrievedCrossFormulalist);
  }

  @Override
  public CrossFormulaDto getCrossFormulaByIdentifier(String identifier) {
    CrossFormula crossFormula = crossFormulaRepository.findByIdentifier(identifier);
    return templateMapper.crossFormulaToCrossFormulaDto(crossFormula);
  }

  @Override
  public CrossFormulaValueDto getCrossFormulaValueByIdentifier(CrossFormulaValueReqDto req) {
    CrossFormulaValueDto crossFormulaValueDto = new CrossFormulaValueDto();
    CrossFormula crossFormula = crossFormulaRepository.findByIdentifier(
        req.getCrossFormulaIdentifier());
    if (crossFormula == null) {
      System.out.println("This CrossFormula doesn't exist: " + req.getCrossFormulaIdentifier());
      crossFormulaValueDto.setValue(null);
    } else {
      List<MetricTemplateInstance> metricTemplateInstanceList = metricTemplateInstanceSearchService.findCrossFormulaInputs(
          req,
          crossFormula);
      crossFormulaValueDto.setIdentifier("$CrossFormula(" + crossFormula.getIdentifier() + ")");
      if (metricTemplateInstanceList.isEmpty()) {
        crossFormulaValueDto.setValue(null);
      } else {
        CrossFormulaDetails details = new CrossFormulaDetails();
        details.setMetric(crossFormula.getMetricName());
        details.setOperation(crossFormula.getOperation().toString());
        details.setPeriodIdentifiers(metricTemplateInstanceList.stream()
            .map(metricTemplateInstance -> metricTemplateInstance.getPeriod().getIdentifier())
            .collect(toList()));
        details.setTemplate(crossFormula.getTemplate().getName());
        crossFormulaValueDto.setDetails(details);
        crossFormulaValueDto
            .setValue(applyOperator(crossFormula, metricTemplateInstanceList, req.getSourceDate()));
      }
    }
    return crossFormulaValueDto;
  }

  @Override
  public CrossFormulaDto getCrossFormulaById(Long id) {
    CrossFormula crossFormula = crossFormulaRepository.findById(id).orElse(null);
    return templateMapper.crossFormulaToCrossFormulaDto(crossFormula);
  }

  @Override
  @Transactional
  public boolean deleteCrossFormulaById(Long id) {
    CrossFormula crossFormulaToDelete = crossFormulaRepository.findById(id).orElse(null);
    if (isCrossFormulaUsed(crossFormulaToDelete)) {
      return false;
    }
    crossFormulaRepository.deleteById(id);
    return true;
  }

  private boolean isCrossFormulaUsed(CrossFormula crossFormula) {
    if (crossFormula == null) {
      return false;
    }
    String crossFormulaToken = "$CrossFormula(" + crossFormula.getIdentifier() + ")";
    return templateInstanceRepository.existsByRepresentationContains(crossFormulaToken);
  }

  private Double applyOperator(CrossFormula crossFormula,
      List<MetricTemplateInstance> metricTemplateInstanceList,
      Date date) {
    Map<String, Double> values = extractValuesByKey(crossFormula.getMetricKey(),
        metricTemplateInstanceList, date);
    switch (crossFormula.getOperation()) {
      case SUM:
        return sum(values);
      case AVG:
        return avg(values);
      case MAX:
        return max(values);
      case MIN:
        return min(values);
      case COUNT:
        return count(values);
      case FIRST:
        return first(values);
      case LAST:
        return last(values);
      default:
        return null;
    }
  }

  private void replaceIdentifierInAllTemplateInstance(CrossFormula old, CrossFormula recent) {
    templateInstanceRepository.replaceIdentifierInAllTemplateInstance(
        "$CrossFormula(" + old.getIdentifier() + ")",
        "$CrossFormula(" + recent.getIdentifier() + ")");
  }


  private Map<String, Double> extractValuesByKey(String metricKey,
      List<MetricTemplateInstance> metricTemplateInstanceList, Date date) {
    Map<String, Double> values = new HashMap<>();
    for (MetricTemplateInstance aMetricTemplateInstance : metricTemplateInstanceList) {
      JSONObject submission;
      if (aMetricTemplateInstance.hasReviews()) {
        MetricTemplateInstanceReview review = metricUtilsService
            .findLastReviewByInstanceAndDate(aMetricTemplateInstance, date);
        if (review != null) {
          submission = new JSONObject(review.getTemplateData().getSubmission());
        } else {
          submission = new JSONObject(aMetricTemplateInstance.getTemplateData().getSubmission());
        }
      } else {
        submission = new JSONObject(aMetricTemplateInstance.getTemplateData().getSubmission());
      }
      Iterator<String> keysItr = submission.keys();
      while (keysItr.hasNext()) {
        String aKey = keysItr.next();
        if (aKey.equals(metricKey)) {
          JSONObject aValueObject = submission.getJSONObject(aKey);
          try {
            aValueObject.getDouble("_value");
            values.put(aMetricTemplateInstance.getPeriod().getIdentifier(),
                aValueObject.getDouble("_value"));
          } catch (RuntimeException ex) {
            values.put(aMetricTemplateInstance.getPeriod().getIdentifier(), null);
          }
          break;
        }
      }
    }
    return values;
  }

  private Double last(Map<String, Double> values) {
    ArrayList<String> identifiers = new ArrayList<>(values.keySet());
    identifiers.sort(new IdentifierComparator(orderedParameterRepository));
    return values.get(identifiers.get(identifiers.size() - 1));
  }

  private Double first(Map<String, Double> values) {
    ArrayList<String> identifiers = new ArrayList<>(values.keySet());
    identifiers.sort(new IdentifierComparator(orderedParameterRepository));
    return values.get(identifiers.get(0));
  }

  private Double count(Map<String, Double> values) {
    return (double) values.size();
  }

  private Double min(Map<String, Double> values) {
    Double result;
    result = values.values().iterator().next();
    for (Double value : values.values()) {
      result = Math.min(result, value);
    }
    return result;
  }

  private Double max(Map<String, Double> values) {
    Double result;
    result = values.values().iterator().next();
    for (Double value : values.values()) {
      result = Math.max(result, value);
    }
    return result;
  }

  private Double avg(Map<String, Double> values) {
    Double result;
    result = (double) 0;
    for (Double value : values.values()) {
      result += value;
    }
    return result / values.size();
  }

  private Double sum(Map<String, Double> values) {
    Double result;
    result = (double) 0;
    for (Double value : values.values()) {
      if (value != null) {
        result += value;
      }
    }
    return result;
  }
}
