package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.converters.mappers.ProfileMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.CategorySpreadsheetConfiguration;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateDefaultAllocation;
import com.africinvest.erp.domain.deliverable.TemplateRule;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.dto.deliverables.TemplateRuleDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.TemplateAllocationStrategyEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.CategorySpreadsheetConfigurationRepository;
import com.africinvest.erp.repository.deliverable.TemplateDefaultAllocationRepository;
import com.africinvest.erp.repository.deliverable.TemplateRuleRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Deliverables.ICompanyMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricsAllocationRulesService;
import com.africinvest.erp.service.Deliverables.ITemplateService;
import java.util.*;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class MetricsAllocationRulesServiceImpl implements IMetricsAllocationRulesService {


  private static final String SUMMARY_FIELD = "visible";
  private static final String ENTRY_FIELD = "entryVisible";
  private static final String AT_ENTRY = "At Entry";

  private final TemplateRuleRepository templateRuleRepository;
  private final ProfileMapper profileMapper;
  private final TemplateDefaultAllocationRepository templateDefaultAllocationRepository;
  private final CategorySpreadsheetConfigurationRepository categorySpreadsheetConfigurationRepository;
  private final IPushNotificationService pushNotificationService;
  private final ParameterRepository parameterRepository;
  private final TemplateMapper templateMapper;
  private final ITemplateService templateService;
  private final CompanyRepository companyRepository;
  private final ICompanyMetricUtilsService companyMetricUtilsService;

  @Override
  @Transactional
  @Async
  public void applyTemplateAllocationRulesToAllCompanies(Parameter categoryParam, AIUser user) {
    Long start = System.currentTimeMillis();
    long actual = System.currentTimeMillis();
    start = actual;
    try {
      this.applyTemplateAllocationRules(categoryParam);
      actual = System.currentTimeMillis();
    } catch (Exception exception) {
      throw exception;
    }
    this.pushNotificationService.pushToUser(user.getId() + QuestAppTypeEnum.ERP.toString(), "templateRulesExecutionStatus", "Done");
  }

  @Transactional
  public List<Template> applyTemplateAllocationRules(Parameter categoryParam) {
    List<Template> result = new ArrayList<>();
    List<TemplateRule> rules = extractTemplateRulesByCategory(categoryParam);
    rules.sort(Comparator.comparing(TemplateRule::getRank));
    List<Long> companiesIds = new ArrayList<>();
    List<CategorySpreadsheetConfiguration> configurations = new ArrayList<>();
    for (TemplateRule rule : rules) {
      Set<Template> templateSet = new HashSet<>();

      rule.getTemplateGroups().forEach(templateGroup -> {
        templateSet.addAll(templateGroup.getTemplates());
      });
      Set<Company> companies = new HashSet<>();
      companies.addAll(rule.getCompanies());
      companies.addAll(templateService.fetchCompaniesByProfile(rule.getCompanyProfiles()));
      templateSet.addAll(rule.getTemplates());
      result = new ArrayList<>(templateSet);

      for (Company company : companies) {
        companiesIds.add(company.getId());
        CategorySpreadsheetConfiguration configuration = company.getCategorySpreadsheetConfiguration(
            categoryParam);
        if (configuration == null) {
          configuration = new CategorySpreadsheetConfiguration(categoryParam);
          company.getSpreadsheetConfiguration().getCategorySpreadsheetConfigurationList()
              .add(configuration);
        }
        configuration.getCustomAffectationTemplates().clear();
        configuration.getCustomAffectationTemplates().addAll(result);
        configurations.add(configuration);

      }

    }
    List<Company> defaultRulesCompanies;
    if (!companiesIds.isEmpty()) {
      defaultRulesCompanies = companyRepository.findRemainingCompanies(companiesIds);
    } else {
      defaultRulesCompanies = companyRepository.findAll();
    }

    result = extractTemplateFromDefaultAllocation(categoryParam).stream()
        .map(templateDto -> templateMapper.templateDtoToTemplate(templateDto)).collect(toList());
    for (Company company : defaultRulesCompanies) {
      CategorySpreadsheetConfiguration configuration = company.getCategorySpreadsheetConfiguration(
          categoryParam);
      if (configuration == null) {
        configuration = new CategorySpreadsheetConfiguration(categoryParam);
        company.getSpreadsheetConfiguration().getCategorySpreadsheetConfigurationList()
            .add(configuration);
      }
      configuration.getCustomAffectationTemplates().clear();
      configuration.getCustomAffectationTemplates().addAll(result);
      configurations.add(configuration);
    }
    categorySpreadsheetConfigurationRepository.saveAll(configurations);

    return result;
  }

  @Override
  @Transactional
  public List<TemplateDto> applyTemplateAllocationRules(Company company, Parameter categoryParam) {
    List<TemplateDto> result;
    List<TemplateRuleDto> rules = extractTemplateRuleDtosByCategory(categoryParam);
    rules.sort(Comparator.comparing(TemplateRuleDto::getOrder));
    TemplateRuleDto rule = findMatchedRule(company, rules);
    if (rule == null) {
      result = extractTemplateFromDefaultAllocation(categoryParam);
    } else {
      Set<TemplateDto> templateDtoSet = new HashSet<>();
      rule.getTemplateGroups().forEach(templateGroupDto -> {
        templateDtoSet.addAll(templateGroupDto.getTemplates());
      });
      templateDtoSet.addAll(rule.getTemplates());
      result = new ArrayList<>(templateDtoSet);
    }
    CategorySpreadsheetConfiguration configuration = company.getCategorySpreadsheetConfiguration(
        categoryParam);
    if (configuration == null) {
      configuration = new CategorySpreadsheetConfiguration(categoryParam);
      company.getSpreadsheetConfiguration().getCategorySpreadsheetConfigurationList()
          .add(configuration);
      categorySpreadsheetConfigurationRepository.save(configuration);
    }
    configuration.getCustomAffectationTemplates().clear();
    configuration.getCustomAffectationTemplates()
        .addAll(templateMapper.templateDtoListToTemplateList(result));
    return result;
  }

  @Override
  public List<TemplateDto> applyTemplateAllocationRules(Company company) {
    Set<TemplateDto> result = new HashSet<>();
    List<Parameter> categories = parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(
        ParameterTypeEnum.METRIC_CATEGORY);
    categories.forEach(
        categoryParam -> result.addAll(this.applyTemplateAllocationRules(company, categoryParam)));
    return new ArrayList<>(result);
  }

  private List<TemplateDto> extractTemplateFromDefaultAllocation(Parameter categoryParam) {
    List<TemplateDto> result = new ArrayList<>();
    TemplateDefaultAllocation templateDefaultAllocation = templateDefaultAllocationRepository.findFirstByCategoryParam(
        categoryParam);
    TemplateAllocationStrategyEnum strategy = templateDefaultAllocation != null ? templateDefaultAllocation.getDefaultStrategy() : null;
    if (strategy == null || strategy.equals(TemplateAllocationStrategyEnum.NONE)) {
      result = new ArrayList<>();
    } else if (strategy.equals(TemplateAllocationStrategyEnum.ALL)) {
      List<Template> templates = this.templateService.getTemplatesByCategory(categoryParam);
      for (Template template : templates) {
        result.add(templateMapper.templateToTemplateDto(template));
      }
    } else if (strategy.equals(TemplateAllocationStrategyEnum.CUSTOM)) {
      result.addAll(templateMapper.templateSetToTemplateDtoSet(
          templateDefaultAllocation.getCustomAffectationTemplates()));
    }
    return result;
  }

  private TemplateRuleDto findMatchedRule(Company company, List<TemplateRuleDto> rules) {
    for (TemplateRuleDto rule : rules) {
      if (isMatch(company, rule)) {
        return rule;
      }
    }
    return null;
  }

  private boolean isMatch(Company company, TemplateRuleDto rule) {
    if (rule.getCompaniesShortName().stream()
        .anyMatch(shortName -> shortName.equals(company.getShortName()))) {
      return true;
    }
    List<CompanyProfile> companyProfiles = (List<CompanyProfile>) companyMetricUtilsService.findProfileByCompany(
        company).getResults();
    List<CompanyProfileDto> companyProfileDtoList = profileMapper.companyProfileListToCompanyProfileDtoList(
        companyProfiles);
    if (rule.getCompanyProfiles().stream().anyMatch(
        ruleCompanyProfile -> companyProfileDtoList.stream()
            .anyMatch(cp -> cp.getId().equals(ruleCompanyProfile.getId())))) {
      return true;
    }
    return false;
  }

  private List<TemplateRuleDto> extractTemplateRuleDtosByCategory(Parameter categoryParam) {
    return templateMapper.templateRuleListToTemplateRuleDtoList(
        templateRuleRepository.findAllByCategoryParam(categoryParam));
  }

  private List<TemplateRule> extractTemplateRulesByCategory(Parameter categoryParam) {
    return templateRuleRepository.findAllByCategoryParam(categoryParam);
  }

}
