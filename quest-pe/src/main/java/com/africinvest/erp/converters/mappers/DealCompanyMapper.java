package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.GICSParticipation;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyCustomIndicator;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.company.CompanyCustomIndicatorDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.deal.overview.*;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.repository.parameter.DelegationRepository;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.erp.service.impl.questConfig.QuestConfigServiceImpl;
import com.africinvest.erp.views.*;
import com.africinvest.erp.views.InvestmentEntityView.FundView;
import java.util.*;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Mapper(
    config = GlobalMapperConfig.class,
    uses = {
        InvestmentEntityMapper.class,
        ParameterMapper.class,
        CompanyMapper.class,
        AIUserMapper.class,
        FundMapper.class,
        WorkflowDefinitionMapper.class,
        FollowOnDealMapper.class,
        SPVMapper.class,
        InvestorMapper.class,
        GICSMapper.class,
        LocationMapper.class,
        AfricinvestEntityMapper.class,
        DealStakeholderMapper.class,
        CurrencyMapper.class,
        DealCompanyParametersMapper.class,
        OtherAEParameterMapper.class,
        ICApprovalMapper.class,
        SubmittedFormMapper.class,
        CommonMapperService.class,
        DocumentMapper.class,
        AddressMapper.class,
        DealSourceMapper.class,
        GICSMapper.class
    })

@Component
public abstract class DealCompanyMapper {

  private final CalculationKey calculationKey = CalculationKey.SECTORS_MODE;
  @Autowired
  protected WorkflowDefinitionRepository workflowDefinitionRepository;
  @Autowired
  protected DelegationRepository delegationRepository;
  @Autowired
  protected LocationMapper locationMapper;
  @Autowired
  InvestmentEntityMapper investmentEntityMapper;
  @Autowired
  private FundMapper fundMapper;
  @Autowired
  private ParameterMapper parameterMapper;
  @Autowired
  private QuestConfigServiceImpl questConfigService;

  public abstract CompanyCustomIndicatorDto companyCustomIndicatorToCompanyCustomIndicatorDto(
      CompanyCustomIndicator customIndicator);


  public abstract CompanyCustomIndicator companyCustomIndicatorDtoToCompanyCustomIndicator(
      CompanyCustomIndicatorDto dto);


  @Mapping(target = "anticipatedOwnership", source = "company.anticipatedOwnership")
  public abstract CashInOutDto dealToCashInOutDto(Deal deal);


  @Mapping(target = "companyKeys", source = "company.companyKeyDates")
  public abstract OverviewCompanykeyDateDto dealToCompanykeyDateDto(Deal deal);


  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "salaries", ignore = true)
  @Mapping(target = "revenue", ignore = true)
  protected abstract CompanySizeDto dealToCompanySizeDto(Deal deal,
      @MappingTarget CompanySizeDto companySizeDto);


  @Mapping(target = "companyCustomIndicators", source = "customIndicators")
  protected abstract CompanySizeDto companyToCompanySizeDto(Company company,
      @MappingTarget CompanySizeDto companySizeDto);


  public CompanySizeDto dealToCompanySizeDto(Deal deal) {
    CompanySizeDto companySizeDto = new CompanySizeDto();
    companySizeDto = dealToCompanySizeDto(deal, companySizeDto);
    companySizeDto = companyToCompanySizeDto(deal.getCompany(), companySizeDto);
    return companySizeDto;
  }

  @Mapping(target = "companyName", source = "company.shortName")
  @Mapping(target = "fund", source = "deal", qualifiedByName = "getFirstFundName")
  @Mapping(target = "dealStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus.label")
  @Mapping(target = "totalDealSize", source = "deal", qualifiedByName = "getTotalDealSize")
  @Mapping(target = "investmentType", source = "investmentTypeParameter.value")
  @Mapping(target = "country", source = "company.fullAddress.country.genericName")
  public abstract RelatedDealModelDTO dealToRelatedDealModelDto(Deal deal);

  @Named("getFirstFundName")
  public String getFirstFundName(Deal deal) {
    if (deal.getFirstInvestment() == null || deal.getFirstInvestment().getInvestmentEntity() == null) return null;
    return deal.getFirstInvestment().getInvestmentEntity().getShortName();
  }

  @Mapping(target = "equityCapitalRepresentative", source = "company.equityCapitalRepresentative")
  @Mapping(target = "expectedInvestmentDate", source = "company.expectedInvestmentDate")
  @Mapping(target = "comments", source = "comments", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "reasonOfRejection", source = "reasonOfRejection", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "dealInfoparams", source = "otherDealParameters")
  @Mapping(target = "allocationCriteria", source = "allctCrit")
  @Mapping(target = "countriesOfOperations", source = "company.countriesParticipationOfOperations")
  public abstract DealInfoDto dealToDealInfoDto(Deal deal);


  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertDateToTimestamp")
  public abstract OverviewIcApprovalDto dealToIcApprovalOverviewDto(Deal deal);


  @Mapping(target = "firstInvestmentEntity", source = "firstInvestment")
  @Mapping(target = "coInvestmentEntities", source = "coInvestments")
  @Mapping(target = "office", source = "company.office")
  public abstract MainInformationsDto dealToMainInformationsDto(Deal deal);


  @Mapping(target = "businessDescription", source = "company.businessDescription")
  @Mapping(target = "shareholdingText", source = "company.shareholdingText")
  @Mapping(target = "keyStakeholders", source = "company.keyStakeholders")
  @Mapping(target = "officersAndDirectors", source = "officersAndDirectorsInfo")
  public abstract OverviewMainTermsDto dealToMainTermsDto(Deal deal);


  @Mapping(target = "comments", source = "comments", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "valuationAtEntry", source = "valuationAtEntries")
  public abstract MultiplesDto dealToMultiplesDto(Deal deal);


  public OverviewCompanyProfileDto dealToOverviewCompanyProfileDto(Deal deal) {
    OverviewCompanyProfileDto overviewCompanyProfileDto = new OverviewCompanyProfileDto();
    overviewCompanyProfileDto = dealToOverviewCompanyProfileDto(deal, overviewCompanyProfileDto);
    overviewCompanyProfileDto = companyToOverviewCompanyProfileDto(deal.getCompany(),
        overviewCompanyProfileDto);
    return overviewCompanyProfileDto;
  }

  public List<InvestmentTimelineDTO> companyToInvestmentTimelineDto(Company company) {
    if (company == null || company.getCompanyKeyDates() == null) return List.of();
    return company.getCompanyKeyDates()
            .stream()
            .map(this::companyKeyDateToInvestmentTimelineDto)
            .toList();
  }

  private InvestmentTimelineDTO companyKeyDateToInvestmentTimelineDto(CompanyKeyDate companyKeyDate) {
    InvestmentTimelineDTO dto = new InvestmentTimelineDTO();
    dto.setDate(companyKeyDate.getDate());
    if (companyKeyDate.getCompanyKeyParameter() != null) {
      dto.setKeyLabel(companyKeyDate.getCompanyKeyParameter().getValue());
    }
    return dto;
  }

  @Mapping(target = "name", ignore = true)
  @Mapping(target = "dropboxLink", ignore = true)
  protected abstract OverviewCompanyProfileDto dealToOverviewCompanyProfileDto(Deal deal,
      @MappingTarget OverviewCompanyProfileDto overviewCompanyProfileDto);


  @Mapping(target = "sectors", source = "sectorsParticipation")
  @Mapping(target = "countriesOfOperations", source = "countriesParticipationOfOperations")
  @Mapping(target = "sector", source = "companySector")
  @Mapping(target = "groupIndustry", source = "companyGroupIndustry")
  @Mapping(target = "industry", source = "companyIndustry")
  @Mapping(target = "subIndustry", source = "companySubIndustry")
  @Mapping(target = "delegation", source = "company", qualifiedByName = "getDelegationFromCompany")
  @Mapping(target = "companyProfileparams", source = "otherCompanyParameters")
  @Mapping(target = "companyKeys", source = "companyKeyDates")
  @Mapping(target = "companyDescription", source = "description")
  @Mapping(target = "financialESGSector", ignore = true)
  protected abstract OverviewCompanyProfileDto companyToOverviewCompanyProfileDto(Company company,
      @MappingTarget OverviewCompanyProfileDto overviewCompanyProfileDto);


  @Mapping(target = "cashInOut", source = "deal")
  @Mapping(target = "companyProfile", source = "deal")
  @Mapping(target = "companySize", source = "deal")
  @Mapping(target = "dealInfo", source = "deal")
  @Mapping(target = "overviewIcApproval", source = "deal")
  @Mapping(target = "mainInformations", source = "deal")
  @Mapping(target = "overviewMainTerms", source = "deal")
  @Mapping(target = "multiples", source = "deal")
  @Mapping(target = "overviewCompanykeys", source = "deal")
  @Mapping(target = "investmentType", source = "investmentTypeParameter")
  @Mapping(target = "dealStatus", source = "process.currentStatus.name")
  @Mapping(target = "dealStatusDto", source = "dynamicLifeCycle.workflowInstance.currentStatus", qualifiedByName = "statusToStatusDtoIgnoreOriginal")
  @Mapping(target = "followOnDeal", source = "currentFollowOnDeal")
  @Mapping(target = "hasFollowOn", source = "deal", qualifiedByName = "getHasFollowOn")
  @Mapping(target = "fund", source = "firstInvestment.investmentEntity")
  @Mapping(target = "cofunds", source = "deal", qualifiedByName = "getCofunds")
  @Mapping(target = "deals", source = "company.deals", qualifiedByName = "getCompanyDealNames")
  @Mapping(target = "status", source = "company.dynamicCompanyStatus")
  @Mapping(target = "country", source = "company.fullAddress.country")
  public abstract DealCompanyOverviewDto dealToDealCompanyOverviewDto(Deal deal);

  @Named("getCofunds")
  protected List<FundNameDto> getCofunds(Deal deal) {
    return deal.getCoInvestments().stream().map(InvestmentEntity::getInvestmentEntity).map(fundMapper::fundToFundNameDto)
        .collect(Collectors.toList());
  }

  @Mapping(target = "identifiedDate", source = "creationDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "companyShortName", source = "company.shortName")
  @Mapping(target = "office", source = "company.office")
  @Mapping(target = "sectors", source = "company", qualifiedByName = "getCompanySectors")
  @Mapping(target = "country", source = "company.fullAddress.country")
  @Mapping(target = "dealStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus.label")
  @Mapping(target = "dealStatusColor", source = "deal", qualifiedByName = "extractDealStatusColor")
  @Mapping(target = "funds", source = "deal", qualifiedByName = "getFunds")
  @Mapping(target = "totalDealSize", source = "deal", qualifiedByName = "getTotalDealSize")
  @Mapping(target = "investmentEntities", source = "deal", qualifiedByName = "getInvestmentEntities")
  @Mapping(target = "companyStatus", source = "company.dynamicCompanyStatus", qualifiedByName = "toReadableCompanyStatusString")
  @Mapping(target = "businessDescription", source = "company.businessDescription")
  @Mapping(target = "companyDescription", source = "company.description")
  @Mapping(target = "africinvestSector", source = "deal", qualifiedByName = "getAfricinvestSector")
  @Mapping(target = "investmentType", source = "investmentTypeParameter")
  public abstract DealGridDto dealToDealGridDto(Deal deal);


  @Mapping(target = "identifiedDate", source = "creationDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "companyShortName", source = "company.shortName")
  @Mapping(target = "companyId", source = "company.id")
  @Mapping(target = "office", source = "company.office")
  @Mapping(target = "sectors", source = "company", qualifiedByName = "getCompanySectors")
  @Mapping(target = "country", source = "company.fullAddress.country")
  @Mapping(target = "dealStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus.label")
  @Mapping(target = "dealStatusColor", source = "deal", qualifiedByName = "extractDealStatusColor")
  @Mapping(target = "funds", source = "deal", qualifiedByName = "getFunds")
  @Mapping(target = "totalDealSize", source = "deal", qualifiedByName = "getTotalDealSize")
  @Mapping(target = "investmentEntities", source = "deal", qualifiedByName = "getInvestmentEntities")
  @Mapping(target = "companyStatus", source = "company.dynamicCompanyStatus", qualifiedByName = "toReadableCompanyStatusString")
  @Mapping(target = "businessDescription", source = "company.businessDescription")
  @Mapping(target = "companyDescription", source = "company.description")
  @Mapping(target = "africinvestSector", source = "deal", qualifiedByName = "getAfricinvestSector")
  @Mapping(target = "investmentType", source = "investmentTypeParameter")
  public abstract DealViewDto dealViewTodealViewDto(DealView deal);

  @Mapping(target = "companyName", source = "company.shortName")
  @Mapping(target = "fundShortName", source = "deal", qualifiedByName = "getFundNameFromDealView")
  @Mapping(target = "dealName", source = "deal", qualifiedByName = "getDealName")
  @Mapping(target = "dealShortName", source = "deal", qualifiedByName = "getDealShortName")
  @Mapping(target = "concreteStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus.relatedConcreteStatus", qualifiedByName = "toString")
  public abstract DealNameDto dealViewToDealNameDto(DealView deal);

  @Named("getDealName")
  public String getDealName(DealView deal) {
    String dealName = deal.getCompany() != null ? deal.getCompany().getName() : "";
    if (deal.getFirstInvestment() != null) {
      dealName = dealName.concat("_").concat(
              deal.getFirstInvestment().getInvestmentEntity() != null ? deal.getFirstInvestment().getInvestmentEntity().getShortName()
                      : "(Unspecified_Fund)");
    }
    for (InvestmentEntityView coInvestment : deal.getCoInvestments()) {
      dealName = dealName.concat("_")
              .concat(coInvestment.getInvestmentEntity().getShortName());
    }
    return dealName;
  }
  @Named("getDealShortName")
  public String getDealShortName(DealView deal) {
    String dealShortName = deal.getCompany().getShortName();

    if (deal.getFirstInvestment() != null) {
      dealShortName = dealShortName.concat("_").concat(
              deal.getFirstInvestment().getInvestmentEntity() != null ? deal.getFirstInvestment().getInvestmentEntity().getShortName()
                      : "(Unspecified_Fund)");
    }
    for (InvestmentEntityView coInvestment : deal.getCoInvestments()) {
      if (deal.getCompany() != null && deal.getCompany().getCompanyOpportunities().isEmpty()) {
        dealShortName = dealShortName.concat("_")
                .concat(coInvestment.getInvestmentEntity().getShortName());

      }
    }
    return dealShortName;
  }
  @Named("getFundNameFromDealView")
  protected String getFundNameFromDealView(DealView dealView) {
    if (dealView.getFirstInvestment() == null) {
      return null;
    }

    return dealView.getFirstInvestment().getInvestmentEntity() == null
            ? "Unspecified_Fund"
            : dealView.getFirstInvestment().getInvestmentEntity().getShortName();
  }
  @Named("getAfricinvestSector")
  protected String getAfricinvestSector(Deal deal) {
    if (deal.getCompany().getAfricinvestSector() != null) {
      return parameterMapper.parameterToParameterDto(deal.getCompany().getAfricinvestSector())
          .getValue();
    } else {
      return null;
    }
  }

  @Named("getAfricinvestSector")

  protected String getAfricinvestSector(DealView deal) {
    if (deal.getCompany().getAfricinvestSector() != null) {
      return deal.getCompany().getAfricinvestSector()
          .getValue();
    } else {
      return null;
    }
  }

  @Named("getFunds")
  protected ArrayList<FundNameDto> getFunds(Deal deal) {
    ArrayList<FundNameDto> fundNameDtos = new ArrayList<>();
    if (deal.getFirstInvestment() != null
        && deal.getFirstInvestment().getInvestmentEntity() != null) {
      fundNameDtos.add(
          fundMapper.fundToFundNameDto(deal.getFirstInvestment().getInvestmentEntity()));
    }
    fundNameDtos.addAll(
        deal.getCoInvestments().stream().map(InvestmentEntity::getInvestmentEntity).map(fundMapper::fundToFundNameDto).collect(
            Collectors.toSet()));

    return fundNameDtos;
  }


  @Named("getFunds")
  protected ArrayList<FundView> getFunds(DealView deal) {
    ArrayList<FundView> fundNameDtos = new ArrayList<>();
    if (deal.getFirstInvestment() != null
        && deal.getFirstInvestment().getInvestmentEntity() != null) {
      fundNameDtos.add(
          deal.getFirstInvestment().getInvestmentEntity());
    }
    fundNameDtos.addAll(deal.getCoInvestments().stream().map(InvestmentEntityView::getInvestmentEntity).collect(Collectors.toSet()));

    return fundNameDtos;
  }


  @Named("getTotalDealSize")
  protected double getTotalDealSize(Deal deal) {
    double dealSize = 0;
    if (deal.getFirstInvestment() != null
        && deal.getFirstInvestment().getInvestmentSize() != null) {
      dealSize += deal.getFirstInvestment().getInvestmentSize();
    }
    for (InvestmentEntity coInvestment : deal.getCoInvestments()) {
      if (coInvestment.getInvestmentSize() != null) {
        dealSize += coInvestment.getInvestmentSize();
      }
    }
    return dealSize;
  }

  @Named("getTotalDealSize")
  protected double getTotalDealSize(DealView deal) {
    double dealSize = 0;
    if (deal.getFirstInvestment() != null
        && deal.getFirstInvestment().getInvestmentSize() != null) {
      dealSize += deal.getFirstInvestment().getInvestmentSize();
    }
    for (InvestmentEntityView coInvestment : deal.getCoInvestments()) {
      if (coInvestment.getInvestmentSize() != null) {
        dealSize += coInvestment.getInvestmentSize();
      }
    }
    return dealSize;
  }

  @Named("getInvestmentEntities")
  protected DealInvestmentsDto getInvestmentEntities(Deal deal) {
    DealInvestmentsDto dealInvestments = new DealInvestmentsDto();
    if (deal.getFirstInvestment() != null) {
      dealInvestments.setFirstInvestment(
          investmentEntityMapper.investmentEntityToInvestmentEntityDto(deal.getFirstInvestment()));
    }
    if (deal.getCoInvestments() != null) {
      dealInvestments.setCoInvestments(
          deal.getCoInvestments().stream().map(investmentEntityMapper::investmentEntityToInvestmentEntityDto).collect(Collectors.toList()));
    }
    return dealInvestments;
  }

  @Named("getInvestmentEntities")
  protected DealInvestmentsView getInvestmentEntities(DealView deal) {
    DealInvestmentsView dealInvestments = new DealInvestmentsView();
    if (deal.getFirstInvestment() != null) {
      dealInvestments.setFirstInvestment(deal.getFirstInvestment());
    }
    if (deal.getCoInvestments() != null) {
      dealInvestments.setCoInvestments(
          deal.getCoInvestments());
    }
    return dealInvestments;
  }

  @Named("toReadableCompanyStatusString")
  protected String toReadableCompanyStatusString(CompanyDynamicStatusEnum status) {
    String readableStatus = null;
    if (status != null) {
      switch (status) {
        case PIPELINE:
          readableStatus = "Pipeline";
          break;
        case IN_PORTFOLIO:
          readableStatus = "In Portfolio";
          break;
        case EXITED:
          readableStatus = "Exited";
          break;
        case IDENTIFIED:
          readableStatus = "Identified";
          break;
        default: {
          System.out.println("Unsupported status !");
          break;
        }
      }
    }
    return readableStatus;
  }

  @Named("extractDerivativeStatusFromStatus")
  protected List<Status> extractDerivativeStatusFromStatus(Status status) {
    List<Status> statusList = new ArrayList<>(Arrays.asList(status));
    if (status.getOriginalStatus() != null && status.getOriginalStatus().getId() != status.getId()) {
      statusList.addAll(extractDerivativeStatusFromStatus(status.getOriginalStatus()));
    }
    return statusList;
  }

  @Named("extractDealStatusColor")
  @Transactional
  public String extractDealStatusColor(Deal deal) {
    Optional<String> color = Optional.empty();
    if (deal.getDynamicLifeCycle() != null && deal.getDynamicLifeCycle().getWorkflowDefinition() != null
        && deal.getDynamicLifeCycle().getWorkflowDefinition().getCustomWorkflow() != null) {
      WorkflowDefinition workflowDefinition = workflowDefinitionRepository
          .findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
              deal.getDynamicLifeCycle().getWorkflowDefinition().getCustomWorkflow().getId());
      if (workflowDefinition != null) {
        Status statusDefinition = workflowDefinition.getStatusGroup().getStatus().stream()
            .filter(status ->
                status.equals(deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus())
                    || (status.getOriginalStatus() != null
                    && extractDerivativeStatusFromStatus(status.getOriginalStatus()).contains(
                    deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus())))
            .findFirst().orElse(null);
        if (statusDefinition != null) {
          color = Optional.ofNullable(statusDefinition.getColor());
        }
      }
    }
    return color.orElse(null);
  }

  @Named("extractDealStatusColor")
  @Transactional
  public String extractDealStatusColor(DealView deal) {
    Optional<String> color = Optional.empty();
    if (deal.getDynamicLifeCycle() != null && deal.getDynamicLifeCycle().getWorkflowDefinition() != null
        && deal.getDynamicLifeCycle().getWorkflowDefinition().getCustomWorkflow() != null) {
      WorkflowDefinition workflowDefinition = workflowDefinitionRepository
          .findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
              deal.getDynamicLifeCycle().getWorkflowDefinition().getCustomWorkflow().getId());
      if (workflowDefinition != null) {
        Status statusDefinition = workflowDefinition.getStatusGroup().getStatus().stream()
            .filter(status ->
                status.equals(deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus())
                    || (status.getOriginalStatus() != null
                    && extractDerivativeStatusFromStatus(status.getOriginalStatus()).contains(
                    deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus())))
            .findFirst().orElse(null);
        if (statusDefinition != null) {
          color = Optional.ofNullable(statusDefinition.getColor());
        }
      }
    }
    return color.orElse(null);
  }

  @Named("getDelegationFromCompany")
  protected LocationDto getDelegationFromCompany(Company company) {
    if (company.getDelegation() == null) {
      return null;
    }
    Boolean regionalDevelopmentArea = delegationRepository.findById(company.getDelegation().getId())
        .orElse(null).isRegionalDevelopmentArea();
    LocationDto locationDto = locationMapper.locationToLocationDto(company.getDelegation());
    locationDto.setRegionalDevelopmentArea(regionalDevelopmentArea);
    return locationDto;
  }

  @Named("getHasFollowOn")
  protected boolean getHasFollowOn(Deal deal) {
    return deal.getCurrentFollowOnDeal() != null;
  }

}
