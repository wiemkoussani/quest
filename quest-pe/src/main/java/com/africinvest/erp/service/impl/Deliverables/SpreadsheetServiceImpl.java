package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.CategorySpreadsheetConfiguration;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.deliverables.MetricIdentifierDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.CategorySpreadsheetConfigurationRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Deliverables.ICompanyMetricService;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.ISpreadsheetService;
import java.util.*;
import java.util.function.Predicate;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SpreadsheetServiceImpl implements ISpreadsheetService {

  private final CompanyRepository companyRepository;
  private final CategorySpreadsheetConfigurationRepository categorySpreadsheetConfigurationRepository;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  private final ParameterRepository parameterRepository;
  @Lazy
  private final IMetricUtilsService metricUtilsService;

  private final ICompanyMetricService companyMetricService;

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public boolean addIdentifier(Long companyId, String categoryLabel, Period identifier) throws CompanyNotFoundException {
    Company company = companyRepository.findById(companyId).orElseThrow();
    boolean isAllCategorySelected = "null".equals(categoryLabel) || categoryLabel == null;
    boolean unhideExecuted = false;

    if (isAllCategorySelected) {
      List<Parameter> categories = parameterRepository
          .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.METRIC_CATEGORY);
      for (Parameter category : categories) {
        CategorySpreadsheetConfiguration categorySpreadsheetConfiguration = this.createIfAbsentByCompanyAndCategory(
            company, category);
        boolean isDuplicate = categorySpreadsheetConfiguration.getIdentifiers().stream()
            .anyMatch(period -> period.getIdentifier().equals(identifier.getIdentifier()));
        if (isDuplicate) {
          if (companyMetricService.isIdentifierHiddenForModeType(companyId, categoryLabel, identifier.getIdentifier(),
              QuestAppTypeEnum.ERP)) {
            this.unHideIdentifierOnReAddForErp(companyId, categoryLabel, identifier);
            unhideExecuted = true;
          }
          continue;
        }
        categorySpreadsheetConfiguration.getIdentifiers().add(identifier);
      }
    } else {
      Parameter category = metricUtilsService.getParameterFromStringCategory(categoryLabel);
      CategorySpreadsheetConfiguration categorySpreadsheetConfiguration = this.createIfAbsentByCompanyAndCategory(
          company, category);
      boolean isDuplicate = categorySpreadsheetConfiguration.getIdentifiers().stream()
          .anyMatch(period -> period.getIdentifier().equals(identifier.getIdentifier()));
      if (isDuplicate) {
        if (companyMetricService.isIdentifierHiddenForModeType(companyId, categoryLabel, identifier.getIdentifier(),
            QuestAppTypeEnum.ERP)) {
          this.unHideIdentifierOnReAddForErp(companyId, categoryLabel, identifier);
          unhideExecuted = true;
        }
        return unhideExecuted;
      }
      categorySpreadsheetConfiguration.getIdentifiers().add(identifier);
    }
    return unhideExecuted;
  }

  private void unHideIdentifierOnReAddForErp(Long companyId, String categoryLabel, Period identifier) {
    MetricIdentifierDto identifierDto = new MetricIdentifierDto(identifier.getIdentifier(), QuestAppTypeEnum.ERP);
    companyMetricService.unHideSpreadsheetColumn(companyId, categoryLabel, identifierDto);
  }

  @Override
  @Transactional
  public void addTemplate(Long companyId, String categoryLabel, Template template) {
    Company company = companyRepository.findById(companyId).orElseThrow();
    Parameter category = metricUtilsService.getParameterFromStringCategory(categoryLabel);
    CategorySpreadsheetConfiguration categorySpreadsheetConfiguration = this.createIfAbsentByCompanyAndCategory(
        company, category);
    categorySpreadsheetConfiguration.getCustomAffectationTemplates().add(template);
  }

  @Override
  public List<Period> getSpreadsheetIdentifiersByCompanyAndCategoryOpt(Long companyId, String categoryLabel, QuestAppTypeEnum modeType) {

    boolean allCategories = "null".equals(categoryLabel);
    if (allCategories) {
      Set<Period> result = new HashSet<>();
      List<Parameter> categories = parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(
          ParameterTypeEnum.METRIC_CATEGORY);
      categories.forEach(category -> result.addAll(
          getSpreadsheetIdentifiersByCompanyAndCategory(companyId, category.getValue(), modeType)));
      return result.stream().toList();
    } else {
      return getSpreadsheetIdentifiersByCompanyAndCategory(companyId, categoryLabel, modeType).stream()
          .toList();
    }
  }

  @Transactional
  @Override
  public void updateIdentifier(Long companyId, String categoryLabel, Period identifier, String oldIdentifier) {
    Company company = companyRepository.findById(companyId).orElseThrow();
    boolean isAllCategorySelected = "null".equals(categoryLabel) || categoryLabel == null;
    if (isAllCategorySelected) {
      List<Parameter> categories = parameterRepository
          .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.METRIC_CATEGORY);
      for (Parameter category : categories) {
        CategorySpreadsheetConfiguration categorySpreadsheetConfiguration = this.createIfAbsentByCompanyAndCategory(
            company, category);
        categorySpreadsheetConfiguration.getIdentifiers().removeIf(period -> period.getIdentifier().equals(oldIdentifier));
        boolean isDuplicate = categorySpreadsheetConfiguration.getIdentifiers().stream()
            .anyMatch(period -> period.getIdentifier().equals(identifier.getIdentifier()));
        if (isDuplicate) {
          continue;
        }
        categorySpreadsheetConfiguration.getIdentifiers().add(identifier);
        updateMetricTemplateInstances(companyId, category, identifier, oldIdentifier);
      }
    } else {
      Parameter category = metricUtilsService.getParameterFromStringCategory(categoryLabel);
      CategorySpreadsheetConfiguration categorySpreadsheetConfiguration = this.createIfAbsentByCompanyAndCategory(
          company, category);
      categorySpreadsheetConfiguration.getIdentifiers().removeIf(period -> period.getIdentifier().equals(oldIdentifier));
      boolean isDuplicate = categorySpreadsheetConfiguration.getIdentifiers().stream()
          .anyMatch(period -> period.getIdentifier().equals(identifier.getIdentifier()));
      if (isDuplicate) {
        throw new IllegalArgumentException();
      }
      categorySpreadsheetConfiguration.getIdentifiers().add(identifier);
      updateMetricTemplateInstances(companyId, category, identifier, oldIdentifier);
    }

  }

  public void updateMetricTemplateInstances(Long companyId, Parameter category, Period identifier, String oldIdentifier) {
    List<MetricTemplateInstance> metricTemplateInstances = metricTemplateInstanceRepository.findByCompanyIdAndPeriodIdentifierAndCategoryParamId(
        companyId, oldIdentifier, category.getId());
    metricTemplateInstances.forEach(templateInstance -> templateInstance.setPeriod(identifier));
  }

  private Set<Period> getSpreadsheetIdentifiersByCompanyAndCategory(Long companyId,
      String categoryLabel, QuestAppTypeEnum modeType) {
    Company company = companyRepository.findById(companyId).orElseThrow();
    Set<Period> result = new HashSet<>();
    Parameter category = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        categoryLabel, ParameterTypeEnum.METRIC_CATEGORY).get(0);
    List<Period> identifiersFromConfiguration = company.getFromSpreadsheetConfiguration(category, modeType);
    List<Period> identifiersFromMetricTemplateInstance = metricTemplateInstanceRepository.findAllPeriodIdentifierByIdAndCategory(
        companyId, categoryLabel);
    Predicate<Period> hidden = period -> company.getHiddenIdentifiersByCategory(category, modeType)
        .contains(period.getIdentifier());
    identifiersFromMetricTemplateInstance.removeIf(hidden);
    result.addAll(identifiersFromConfiguration);
    result.addAll(identifiersFromMetricTemplateInstance);
    syncSpreadsheetConfiguration(companyId, categoryLabel, identifiersFromMetricTemplateInstance);
    return result;
  }

  @Override
  public Map<String, Set<String>> getDisabledIdentifiersByCompanyAndCategory(Long companyId, String categoryLabel) {

    Map<String, Set<String>> result = new HashMap<>();
    Company company = companyRepository.findById(companyId).orElseThrow();

    boolean allCategories = categoryLabel == null || categoryLabel.equals("null");
    if (allCategories) {
      List<Parameter> categories = parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(
          ParameterTypeEnum.METRIC_CATEGORY);
      categories.forEach(
          category -> result.put(category.getValue(), getDisabledIdentifiersByCompanyAndCategory(Optional.of(category), company)));
    } else {

      Optional<Parameter> categoryOpt = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
          categoryLabel, ParameterTypeEnum.METRIC_CATEGORY).stream().findFirst();

      result.put(categoryLabel, getDisabledIdentifiersByCompanyAndCategory(categoryOpt, company));
    }
    return result;
  }

  @Override
  @Transactional
  public void enableDisableIdentifierByCompanyAndCategory(Long companyId, String categoryLabel, String identifier) {
    Company company = companyRepository.findById(companyId).orElseThrow(() -> new EntityNotFoundException("Company not found"));

    if (categoryLabel == null) {
      return;
    }

    Parameter category = parameterRepository.findParameterByValueAndTypeAndActiveTrue(categoryLabel, ParameterTypeEnum.METRIC_CATEGORY)
        .stream().findFirst().orElseThrow(() -> new EntityNotFoundException("Category not found"));

    company.getSpreadsheetConfiguration()
        .getCategorySpreadsheetConfigurationList()
        .stream()
        .filter(config -> Objects.equals(config.getTemplateCategory(), category))
        .findFirst()
        .ifPresent(config -> updateDisabledIdentifiers(config, identifier));
  }

  @Transactional
  public void updateDisabledIdentifiers(CategorySpreadsheetConfiguration config, String identifier) {
    Set<String> disabledIdentifiers = config.getDisabledIdentifiers();

    if (!disabledIdentifiers.remove(identifier)) {
      disabledIdentifiers.add(identifier);
    }
  }


  private Set<String> getDisabledIdentifiersByCompanyAndCategory(Optional<Parameter> categoryOpt, Company company) {
    Set<String> disabledIdentifiers = new HashSet<>();
    categoryOpt.flatMap(category -> company.getSpreadsheetConfiguration()
        .getCategorySpreadsheetConfigurationList()
        .stream()
        .filter(config -> Objects.equals(config.getTemplateCategory(), category))
        .findFirst()).ifPresent(config -> disabledIdentifiers.addAll(config.getDisabledIdentifiers()));
    return disabledIdentifiers;
  }

  @Override
  public boolean isDisabledIdentifier(String categoryLabel, Long companyId, String identifier) {
    Optional<Parameter> categoryOpt = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
            categoryLabel, ParameterTypeEnum.METRIC_CATEGORY)
        .stream()
        .findFirst();
    Company company = companyRepository.findById(companyId)
        .orElseThrow(() -> new EntityNotFoundException("company not found"));

    return categoryOpt.map(category -> company.getSpreadsheetConfiguration()
            .getCategorySpreadsheetConfigurationList()
            .stream()
            .filter(config -> Objects.equals(config.getTemplateCategory(), category))
            .map(categorySpreadsheetConfiguration -> categorySpreadsheetConfiguration.getDisabledIdentifiers().contains(identifier))
            .findFirst()
            .orElse(false))
        .orElse(false);
  }


  private void syncSpreadsheetConfiguration(Long companyId, String categoryLabel,
      List<Period> identifiersFromMetricTemplateInstance) {
    Company company = companyRepository.findById(companyId).orElseThrow();
    Parameter category = metricUtilsService.getParameterFromStringCategory(categoryLabel);
    company.getSpreadsheetConfiguration().getCategorySpreadsheetConfigurationList()
        .stream()
        .filter(aConfiguration -> aConfiguration.getTemplateCategory() == category)
        .findFirst()
        .ifPresent(
            categorySpreadsheetConfiguration -> categorySpreadsheetConfiguration.getIdentifiers()
                .addAll(identifiersFromMetricTemplateInstance));
  }

  private CategorySpreadsheetConfiguration createIfAbsentByCompanyAndCategory(Company company,
      Parameter category) {
    CategorySpreadsheetConfiguration result = company.getSpreadsheetConfiguration()
        .getCategorySpreadsheetConfigurationList()
        .stream()
        .filter(categorySpreadsheetConfiguration -> category
            == categorySpreadsheetConfiguration.getTemplateCategory())
        .findFirst()
        .orElse(new CategorySpreadsheetConfiguration(category));
    categorySpreadsheetConfigurationRepository.save(result);
    if (company.getSpreadsheetConfiguration().getCategorySpreadsheetConfigurationList()
        .stream()
        .noneMatch(categorySpreadsheetConfiguration ->
            categorySpreadsheetConfiguration.getTemplateCategory()
                == result.getTemplateCategory())) {
      company.getSpreadsheetConfiguration().getCategorySpreadsheetConfigurationList().add(result);
    }
    return result;
  }
}
