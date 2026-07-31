package com.africinvest.erp.converters.mappers;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.comparator.*;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Deliverables.ITemplateService;
import java.util.ArrayList;
import java.util.List;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {
    CompanyMapper.class,
    TemplateMapper.class,
    ProfileMapper.class,
    CompanyMapper.class,
    ParameterMapper.class,
    AIUserMapper.class,
    AfricinvestEntityMapper.class,
    CatalogMapper.class
})
public abstract class MetricTemplateInstanceMapper {

  @Autowired
  public CompanyRepository companyRepository;
  @Autowired
  public ITemplateService templateService;
  @Autowired
  public TemplateInstanceRepository templateInstanceRepository;
  @Autowired
  public DocumentRepository documentRepository;
  @Autowired
  public ParameterRepository parameterRepository;
  @Autowired
  public AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  @Autowired
  public MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  @Autowired
  public CompanyMapper companyMapper;
  @Autowired
  public TemplateMapper templateMapper;
  @Autowired
  public DocumentMapper documentMapper;


  @Mapping(target = "companyId", source = "company.id")
  @Mapping(target = "category", source = "categoryParam")
  public abstract CompanyMetricResponsibleDto companyMetricResponsibleDtoToCompanyMetricResponsibleDto(
      CompanyMetricResponsible companyMetricResponsible);

  public abstract List<CompanyMetricResponsibleDto> companyMetricResponsibleListToCompanyMetricReponsibleDtoList(
      List<CompanyMetricResponsible> companyMetricResponsibleList);

  //Not using mapper because of repository findById
  public MetricTemplateInstanceDto metricTemplateInstanceToMetricTemplateInstanceDto(
      MetricTemplateInstance metricTemplateInstance) {
    if (metricTemplateInstance == null) {
      return null;
    }
    MetricTemplateInstanceDto response = new MetricTemplateInstanceDto();
    MetricTemplateInstance repoMetricTemplateInstance = metricTemplateInstanceRepository.findById(
        metricTemplateInstance.getId()).orElseThrow();
    response.setId(repoMetricTemplateInstance.getId());
    if (repoMetricTemplateInstance.getCategoryParam() != null) {
      response.setCategory(repoMetricTemplateInstance.getCategoryParam().getValue());
    }
    if (repoMetricTemplateInstance.getCompany() != null) {
      response.setCompany(
          companyMapper.companyToCompanyNameDto(repoMetricTemplateInstance.getCompany()));
    }
    if (repoMetricTemplateInstance.getPeriod() != null) {
      response.setPeriod(repoMetricTemplateInstance.getPeriod());
    }
    if (repoMetricTemplateInstance.getTemplateData() != null
        && repoMetricTemplateInstance.getTemplateData().getTemplateInstance() != null) {
      response.setTemplateInstanceId(
          repoMetricTemplateInstance.getTemplateData().getTemplateInstance().getId());
      response.setTemplateInstanceData(
          repoMetricTemplateInstance.getTemplateData().getSubmission());
    }
    if (repoMetricTemplateInstance.getTemplateInstance() != null) {
      response.setTemplateInstance(
          templateMapper.templateInstanceToTemplateInstanceDto(
              repoMetricTemplateInstance.getTemplateInstance()));
    }
    if (repoMetricTemplateInstance.getTemplate() != null) {
      response.setTemplateDto(
          templateMapper.templateToTemplateDto(repoMetricTemplateInstance.getTemplate()));
    }
    if (repoMetricTemplateInstance.getDocument() != null) {
      response.setDocument(
          documentMapper.documentToDocumentDto(repoMetricTemplateInstance.getDocument()));
    }
    response.setReviews(repoMetricTemplateInstance.getReviews().stream()
        .map(this::metricTemplateInstanceReviewToReviewDtoIgnoreMetricTemplateInstance)
        .collect(toList()));
    if (repoMetricTemplateInstance.getReviews().size() > 0) {
      String templateData = repoMetricTemplateInstance.getLastReview().getTemplateData().getSubmission();
      response.setTemplateData(templateData);
    }
    response.setSourceDate(repoMetricTemplateInstance.getDate());
    return response;
  }

  public abstract List<MetricTemplateInstanceDto> metricTemplateInstanceListToMetricTemplateInstanceDtoList(
      List<MetricTemplateInstance> metricTemplateInstanceList);

  @Mapping(target = "categoryParam", source = "category", qualifiedByName = "setMetricTemplateInstanceCategoryParam")
  @Mapping(target = "templateData", source = "metricTemplateInstanceDto", qualifiedByName = "setMetricTemplateInstanceTemplateData")
  @Mapping(target = "company", source = "company", qualifiedByName = "setMetricTemplateInstanceCompany")
  @Mapping(target = "templateInstance", source = "templateInstanceId", qualifiedByName = "setMetricTemplateInstanceTemplateInstance")
  @Mapping(target = "document", source = "document", qualifiedByName = "setMetricTemplateInstanceDocument")
  @Mapping(target = "template", source = "templateDto")
  @Mapping(target = "reviews", ignore = true)
  public abstract MetricTemplateInstance metricTemplateInstanceDtoToMetricTemplateInstance(
      MetricTemplateInstanceDto metricTemplateInstanceDto);

  @Named("setMetricTemplateInstanceCategoryParam")
  public Parameter setMetricTemplateInstanceCategoryParam(String category) {
    return parameterRepository.findParameterByValueAndTypeAndActiveTrue(category,
        ParameterTypeEnum.METRIC_CATEGORY).get(0);
  }

  @Named("setMetricTemplateInstanceTemplateData")
  public TemplateData setMetricTemplateInstanceTemplateData(
      MetricTemplateInstanceDto metricTemplateInstanceDto) {
    TemplateData templateData;
    if (metricTemplateInstanceDto.getTemplateInstanceData() != null) {
      templateData = templateService.saveTemplateData(
          new TemplateDataDto(metricTemplateInstanceDto.getTemplateInstanceData(),
              metricTemplateInstanceDto.getTemplateInstanceId()));

    } else {
      templateData = new TemplateData();
      if (metricTemplateInstanceDto.getTemplateData() != null) {
        templateData.setSubmission(metricTemplateInstanceDto.getTemplateData());
      }
      templateData.setTemplateInstance(
          templateInstanceRepository.findById(metricTemplateInstanceDto.getTemplateInstanceId())
              .orElseThrow());
    }
    return templateData;
  }

  @Named("setMetricTemplateInstanceCompany")
  public Company setMetricTemplateInstanceCompany(CompanyNameDto companyNameDto) {
    return companyRepository.findById(companyNameDto.getId()).orElse(null);
  }

  @Named("setMetricTemplateInstanceTemplateInstance")
  public TemplateInstance setMetricTemplateInstanceTemplateInstance(Long templateInstanceId) {
    if (templateInstanceId != null) {
      return templateInstanceRepository.findById(templateInstanceId).orElseThrow();
    } else {
      return null;
    }
  }

  @Named("setMetricTemplateInstanceDocument")
  public Document setMetricTemplateInstanceDocument(DocumentDto documentDto) {
    if (documentDto != null) {
      return documentRepository.findById(documentDto.getId()).orElse(null);
    } else {
      return null;
    }
  }

  @Mapping(target = "identifiers", ignore = true)
  public abstract MetricConfiguration metricConfigurationDtoToMetricConfiguration(
      MetricConfigurationDto metricConfigurationDto);

  public abstract MetricConfigurationDto metricConfigurationToMetricConfigurationDto(
      MetricConfiguration metricConfiguration);

  @Mapping(target = "includedCompanies", source = "includedCompanies", qualifiedByName = "setMetricTemplateIncludedCompanies")
  @Mapping(target = "excludedCompanies", source = "excludedCompanies", qualifiedByName = "setMetricTemplateExcludedCompanies")
  public abstract MetricRule metricRuleDtoToMetricRule(MetricRuleDto metricRuleDto);

  @Named("setMetricTemplateIncludedCompanies")
  public List<AfricinvestEntitySummary> setMetricTemplateIncludedCompanies(
      List<AfricinvestEntityDto> includedCompaniesDtos) {
    List<AfricinvestEntitySummary> includedCompanies = new ArrayList<>();
    if (includedCompaniesDtos != null) {
      for (AfricinvestEntityDto africinvestEntityDto : includedCompaniesDtos) {
        includedCompanies.add(
            africinvestEntitySummaryRepository.findById(africinvestEntityDto.getId()).orElse(null));
      }
    }
    return includedCompanies;
  }

  @Named("setMetricTemplateExcludedCompanies")
  public List<AfricinvestEntitySummary> setMetricTemplateExcludedCompanies(
      List<AfricinvestEntityDto> excludedCompaniesDtos) {
    List<AfricinvestEntitySummary> excludedCompanies = new ArrayList<>();
    if (excludedCompaniesDtos != null) {
      for (AfricinvestEntityDto africinvestEntityDto : excludedCompaniesDtos) {
        excludedCompanies.add(
            africinvestEntitySummaryRepository.findById(africinvestEntityDto.getId()).orElse(null));
      }
    }
    return excludedCompanies;
  }

  public abstract MetricRuleDto metricRuleToMetricRuleDto(MetricRule metricRule);

  @Mapping(target = "chartConfiguration", ignore = true)
  @Mapping(target = "companies", ignore = true)
  @Mapping(target = "filteredCompanies", ignore = true)
  @Mapping(target = "countries", ignore = true)
  @Mapping(target = "sectorsGICS", ignore = true)
  @Mapping(target = "funds", ignore = true)
  @Mapping(target = "blocs", ignore = true)
  @Mapping(target = "category", source = "type", qualifiedByName = "setMetricComparatorConfigurationCategory")
  public abstract MetricComparatorConfiguration metricComparatorConfigurationDtoToMetricComparatorConfiguration(
      MetricComparatorConfigurationDto metricComparatorConfigurationDto);

  @Named("setMetricComparatorConfigurationCategory")
  public Parameter setMetricComparatorConfigurationCategory(String type) {
    return parameterRepository.findParameterByValueAndTypeAndActiveTrue(type,
        ParameterTypeEnum.METRIC_CATEGORY).get(0);
  }

  public abstract MetricComparatorIndicatorBloc comparatorIndicatorBlocDtoToMetricComparatorIndicatorBloc(
      ComparatorIndicatorBlocDto comparatorIndicatorBlocDto);

  public abstract MetricComparatorBlocDto metricComparatorBlocToMetricComparatorBlocDto(
      MetricComparatorBloc metricComparatorBloc);

  public abstract ComparatorIndicatorBlocDto metricComparatorIndicatorBlocToComparatorIndicatorBlocDto(
      MetricComparatorIndicatorBloc metricComparatorIndicatorBloc);

  public abstract ComparatorOperationBlocDto metricComparatorOperationBlocToComparatorOperationBlocDto(
      MetricComparatorOperationBloc metricComparatorOperationBloc);

  public abstract ComparatorChartConfigurationDto metricComparatorChartConfigurationToComparatorChartConfigurationDto(
      MetricComparatorChartConfiguration metricComparatorChartConfiguration);

  @AfterMapping
  public void completeComparatorChartConfigurationDto(
      @MappingTarget ComparatorChartConfigurationDto comparatorChartConfigurationDto,
      MetricComparatorChartConfiguration metricComparatorChartConfiguration) {
    if (metricComparatorChartConfiguration.getChartPoints() != null) {
      for (ComparatorChartPoint point : metricComparatorChartConfiguration.getChartPoints()) {
        comparatorChartConfigurationDto.getXValues().add(point.getX());
        comparatorChartConfigurationDto.getYValues().add(point.getY());
        comparatorChartConfigurationDto.getPointNames().add(point.getName());
      }
    }
  }

  @Mapping(target = "countries", source = "countries", qualifiedByName = "getCountriesIds")
  @Mapping(target = "sectorsGICS", source = "sectorsGICS", qualifiedByName = "getSectorsIds")
  @Mapping(target = "type", source = "category.value")
  public abstract MetricComparatorConfigurationDto metricComparatorConfigurationToMetricComparatorConfigurationDto(
      MetricComparatorConfiguration metricComparatorConfiguration);

  @Named("getCountriesIds")
  public List<Long> getCountriesIds(List<Location> countries) {
    List<Long> countriesIds = new ArrayList<>();
    if (countries != null) {
      for (Location country : countries) {
        countriesIds.add(country.getId());
      }
    }
    return countriesIds;
  }

  @Named("getSectorsIds")
  public List<Long> getSectorsIds(List<GICS> sectors) {
    List<Long> sectorsIds = new ArrayList<>();
    if (sectors != null) {
      for (GICS sector : sectors) {
        sectorsIds.add(sector.getId());
      }
    }
    return sectorsIds;
  }

  @Mapping(target = "reviewerGhost", source = "metricTemplateInstanceReview", qualifiedByName = "setMetricTemplateInstanceReviewDtoReviewerGhost")
  public abstract MetricTemplateInstanceReviewDto metricTemplateInstanceReviewToMetricTemplateInstanceReviewDto(
      MetricTemplateInstanceReview metricTemplateInstanceReview);

  @Named("metricTemplateInstanceReviewToIgnoreMetricTemplateInstanceReviewDto")
  @Mapping(target = "reviewerGhost", source = "metricTemplateInstanceReview", qualifiedByName = "setMetricTemplateInstanceReviewDtoReviewerGhost")
  @Mapping(target = "metricTemplateInstance", ignore = true)
  public abstract MetricTemplateInstanceReviewDto metricTemplateInstanceReviewToReviewDtoIgnoreMetricTemplateInstance(
      MetricTemplateInstanceReview metricTemplateInstanceReview);

  @Named("setMetricTemplateInstanceReviewDtoReviewerGhost")
  public String setMetricTemplateInstanceReviewDtoReviewerGhost(
      MetricTemplateInstanceReview metricTemplateInstanceReview) {
    return metricTemplateInstanceReview.getReviewer() != null
        ? metricTemplateInstanceReview.getReviewer().getUniqueName()
        : metricTemplateInstanceReview.getReviewerGhost();
  }
}
