package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ProfileMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateDefaultAllocation;
import com.africinvest.erp.domain.deliverable.TemplateGroup;
import com.africinvest.erp.domain.deliverable.TemplateRule;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.TemplateDefaultAllocationRepository;
import com.africinvest.erp.repository.deliverable.TemplateGroupRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.repository.deliverable.TemplateRuleRepository;
import com.africinvest.erp.repository.userManagement.CompanyProfileRepository;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricsAllocationRulesService;
import com.africinvest.erp.service.Deliverables.ITemplateAffectationService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TemplateAffectationServiceImpl implements ITemplateAffectationService {


  private final ProfileMapper profileMapper;
  private final TemplateMapper templateMapper;
  private final TemplateRepository templateRepository;
  private final IMetricUtilsService metricUtilsService;
  private final IMetricsAllocationRulesService metricsAllocationRulesService;
  private final CompanyRepository companyRepository;
  private final TemplateGroupRepository templateGroupRepository;
  private final CompanyProfileRepository companyProfileRepository;
  private final TemplateRuleRepository templateRuleRepository;
  private final TemplateDefaultAllocationRepository templateDefaultAffectationRepository;
  private final SessionBean sessionBean;


  @Override
  public TemplateAffectationParameters getTemplateAffectationParameters() {
    TemplateAffectationParameters result = new TemplateAffectationParameters();
    result.setCompanies(companyRepository.findAllShortNames());
    result.setTemplates(templateMapper.templateListToTemplateDtoList(
        templateRepository.findAllBySpecificMetricMetaIsNull()));
    result.setTemplateGroups(
        templateMapper.templateGroupListToTemplateGroupDtoList(templateGroupRepository.findAll()));
    result.setCompanyProfiles(
        profileMapper.companyProfileListToCompanyProfileDtoList(
            companyProfileRepository.findAll()));
    return result;
  }

  @Override
  public List<TemplateRuleDto> getTemplateRules(String category) {
    List<TemplateRuleDto> result;
    Parameter categoryParam = metricUtilsService.getParameterFromStringCategory(category);
    List<TemplateRule> rules = templateRuleRepository.findAllByCategoryParam(categoryParam);
    result = rules.stream().map(templateMapper::templateRuleToTemplateRuleDto).collect(toList());
    result.sort(Comparator.comparing(TemplateRuleDto::getOrder));
    return result;
  }

  @Override
  @Transactional
  public void saveTemplateRules(String category, TemplateAllocationDto templateAllocationDto) {
    List<TemplateRule> rules = new ArrayList<>();
    Parameter categoryParam = metricUtilsService.getParameterFromStringCategory(category);
    templateAllocationDto.getRules().forEach(ruleDto -> {
      TemplateRule rule;
      if (ruleDto.getId() != null) {
        rule = templateRuleRepository.findById(ruleDto.getId()).orElse(null);
      } else {
        rule = new TemplateRule();
      }
      assert rule != null;
      rule.setRank(ruleDto.getOrder());
      List<TemplateGroup> templateGroups = (List<TemplateGroup>) templateGroupRepository.findAllById(
          ruleDto.getTemplateGroups().stream().map(TemplateGroupDto::getId).collect(toList()));
      rule.setTemplateGroups(new HashSet<>(templateGroups));
      List<Template> templateList = (List<Template>) templateRepository.findAllById(
          ruleDto.getTemplates().stream().map(TemplateDto::getId).collect(toList()));
      rule.setTemplates(new HashSet<>(templateList));
      List<CompanyProfile> companyProfileList = (List<CompanyProfile>) companyProfileRepository.findAllById(
          ruleDto.getCompanyProfiles().stream().map(CompanyProfileDto::getId).collect(toList()));
      rule.setCompanyProfiles(new HashSet<>(companyProfileList));
      Set<Company> companies = new HashSet<>();
      ruleDto.getCompaniesShortName().forEach(shortName -> companies.add(
          companyRepository.findByShortNameAndActiveIsTrue(shortName).get(0)));
      rule.setCompanies(companies);
      rule.setCategoryParam(categoryParam);
      rules.add(rule);
    });
    templateRuleRepository.saveAll(rules);
    TemplateDefaultAllocation templateDefaultAffectation = templateDefaultAffectationRepository.findFirstByCategoryParam(
        categoryParam);
    if (templateDefaultAffectation == null) {
      templateDefaultAffectation = new TemplateDefaultAllocation();
      templateDefaultAffectation.setCategoryParam(categoryParam);
      templateDefaultAffectationRepository.save(templateDefaultAffectation);
    }
    List<Template> defaultTemplates = (List<Template>) templateRepository.findAllById(
        templateAllocationDto.getCustomAffectationTemplates().stream().map(TemplateDto::getId)
            .collect(toList()));
    templateDefaultAffectation.setCustomAffectationTemplates(new HashSet<>(defaultTemplates));
    templateDefaultAffectation.setDefaultStrategy(templateAllocationDto.getDefaultStrategy());
    if (templateAllocationDto.isSaveWithExecution()) {
      metricsAllocationRulesService.applyTemplateAllocationRulesToAllCompanies(categoryParam,
          sessionBean.getUser());
    }
  }

  @Override
  @Transactional
  public void deleteTemplateRule(Long ruleId) {
    this.templateRuleRepository.deleteById(ruleId);
  }

  @Override
  public TemplateDefaultAllocationDto getTemplateDefaultAllocationByCategory(String category) {
    Parameter categoryParam = metricUtilsService.getParameterFromStringCategory(category);
    TemplateDefaultAllocation templateDefaultAffectation = templateDefaultAffectationRepository.findFirstByCategoryParam(
        categoryParam);
    return templateMapper.templateDefaultAllocationToTemplateDefaultAllocationDto(
        templateDefaultAffectation);
  }
}
