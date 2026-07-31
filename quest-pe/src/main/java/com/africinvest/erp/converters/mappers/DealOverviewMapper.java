package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.GICSParticipation;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.deal.MainTerm;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import com.africinvest.erp.dto.company.CompanyKeyDateModelDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.deal.overview.*;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(
    config = GlobalMapperConfig.class,
    uses = {
        CommonMapperService.class,
        CompanyMapper.class,
        FundMapper.class,
        AIUserMapper.class,
        ParameterMapper.class,
        WorkflowDefinitionMapper.class,
        FollowOnDealMapper.class,
        SPVMapper.class,
        DealCompanyParametersMapper.class,
        SubmittedFormMapper.class,
        AfricinvestEntityMapper.class,
        ICApprovalMapper.class,
        GICSMapper.class,
        DealCompanyMapper.class,
        DocumentMapper.class,
        LocationMapper.class,
        AddressMapper.class,
        CurrencyMapper.class,
        DealSourceMapper.class,
        InvestmentEntityMapper.class,
    })

public abstract class DealOverviewMapper {

  @Autowired
  protected WorkflowDefinitionRepository workflowDefinitionRepository;
  @Autowired
  private DealCompanyParametersMapper dealCompanyParametersMapper;
  @Autowired
  private GICSMapper gICSMapper;
  @Autowired
  private CompanyMapper companyMapper;


  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "coInvIcApprovalDate", source = "coInvIcApprovalDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "investmentType", source = "investmentTypeParameter")
  @Mapping(target = "cofund", source = "coInvestedFund")
  @Mapping(target = "ebitda", source = "company.ebitda")
  @Mapping(target = "netIncome", source = "company.netIncome")
  @Mapping(target = "netEquity", source = "company.netEquity")
  @Mapping(target = "netDebt", source = "company.netDebt")
  @Mapping(target = "totalAssets", source = "company.totalAssets")
  @Mapping(target = "turnover", source = "company.turnover")
  @Mapping(target = "firstInvestmentEntity", source = "firstInvestment")
  @Mapping(target = "coInvestmentEntities", source = "coInvestments")
  @Mapping(target = "onHold", source = "process.currentStatus.onHold")
  @Mapping(target = "dead", source = "process.currentStatus.dead")
  @Mapping(target = "dealStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus")
  @Mapping(target = "followOnDeal", source = "currentFollowOnDeal")
  @Mapping(target = "hasFollowOn", source = "deal", qualifiedByName = "getHasFollowOn")
  @Mapping(target = "allocationCriteria", source = "allctCrit")
  @Mapping(target = "overviewMainTerms", source = "deal", qualifiedByName = "getOverviewMainTermsDtoFromDeal")
  @Mapping(target = "customDealOverview", source = "submittedForm")
  @Mapping(target = "confidential", ignore = true)
  @Mapping(target = "keyFigures", ignore = true)
  @Mapping(target = "mainTerms", ignore = true)
  public abstract DealDetailsDto dealToDealDetailsDto(Deal deal);

  @Mapping(target = "companyName", source = "company.shortName")
  @Mapping(target = "fundShortName", source = "deal", qualifiedByName = "getFundNameFromDeal")
  @Mapping(target = "concreteStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus.relatedConcreteStatus", qualifiedByName = "toString")
  public abstract DealNameDto dealToDealNameDto(Deal deal);


  @Named("getFundNameFromDeal")
  protected String getFundNameFromDeal(Deal deal) {
    if (deal.getFirstInvestment() == null) {
      return null;
    }
    return deal.getFirstInvestment().getInvestmentEntity() == null ? "Unspecified_Fund"
        : deal.getFirstInvestment().getInvestmentEntity().getShortName();
  }

  @Mapping(target = "company.shortName", source = "companyName")
  public abstract Deal dealNameDtoToDeal(DealNameDto dto);

  @Mapping(target = "investmentType", source = "investmentTypeParameter")
  @Mapping(target = "fund", source = "firstInvestment.investmentEntity")
  @Mapping(target = "onHold", source = "process.currentStatus.onHold")
  @Mapping(target = "dead", source = "process.currentStatus.dead")
  @Mapping(target = "dealStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus")
  @Mapping(target = "followOnDeal", source = "currentFollowOnDeal")
  @Mapping(target = "hasFollowOn", source = "deal", qualifiedByName = "getHasFollowOn")
  public abstract BasicDealDetailsDto dealToBasicDealDetailsDto(Deal deal);


  @Mapping(target = "currentStatus", source = "process.currentStatus.name")
  @Mapping(target = "onHold", source = "process.currentStatus.onHold")
  @Mapping(target = "dead", source = "process.currentStatus.dead")
  public abstract DealWorkfowDetailsDto dealToDealWorkfowDetails(Deal deal);

  public abstract CompanyKeyDateModelDto toModel(CompanyKeyDateDto source);

  public abstract List<CompanyKeyDateModelDto> toModelList(List<CompanyKeyDateDto> source);

  @Mapping(target = "identifiedDate", source = "creationDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "localCurrency", source = "currency")
  @Mapping(target = "foreignCurrency", source = "firstInvestment.investmentEntity.currency")
  @Mapping(target = "companyName", source = "company.shortName")
  @Mapping(target = "office", source = "company.office")
  @Mapping(target = "country", source = "company.fullAddress.country")
  @Mapping(target = "sectors", source = "deal", qualifiedByName = "getSectorsFromDeal")
  @Mapping(target = "companySectors", source = "company.companySector")
  @Mapping(target = "businessDescription", source = "company.businessDescription")
  @Mapping(target = "dealStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus.label")
  @Mapping(target = "dealStatusColor", source = "deal", qualifiedByName = "extractDealStatusColor")
  @Mapping(target = "investmentEntities", source = "deal", qualifiedByName = "getInvestmentEntities")
  @Mapping(target = "hotDeal", source = "hotDeal", qualifiedByName = "orderedParameterToParameterDto")
  @Mapping(target = "companyDescription", source = "company.description")
  public abstract DealPortfolioWithPerformanceSimulationDto dealToDealPortfolioWithPerformanceSimulationDto(
      Deal deal);


  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "firstInvestmentEntity", source = "firstInvestment")
  public abstract DealFieldsValidationDto dealToDealFieldsValidationDto(Deal deal);


  @Mapping(target = "firstInvestmentEntity", source = "firstInvestment")
  @Mapping(target = "debt", source = "company.netDebt")
  public abstract DealOverviewDto dealToDealOverviewDto(Deal deal);


  @Mapping(target = "firstInvestmentEntity", source = "firstInvestment")
  @Mapping(target = "coInvestmentEntities", source = "coInvestments")
  @Mapping(target = "dealStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus")
  @Mapping(target = "country", source = "company.fullAddress.country")
  @Mapping(target = "sectors", source = "company.companySector")
  @Mapping(target = "governorate", source = "company.governorate")
  @Mapping(target = "delegation", source = "company.delegation")
  @Mapping(target = "africinvestSector", source = "company.africinvestSector")
  public abstract DealShortcutDto dealToDealShortcut(Deal deal);


  protected List<Status> extractDerivativeStatusFromStatus(Status status) {
    List<Status> statusList = new ArrayList<>(Arrays.asList(status));
    if (status.getOriginalStatus() != null) {
      statusList.addAll(extractDerivativeStatusFromStatus(status.getOriginalStatus()));
    }
    return statusList;
  }


  @Mapping(target = "description", source = "companyDescription")
  @Mapping(target = "companySector", source = "sector")
  @Mapping(target = "companyGroupIndustry", source = "groupIndustry")
  @Mapping(target = "companyIndustry", source = "industry")
  @Mapping(target = "companySubIndustry", source = "subIndustry")
  @Mapping(target = "countriesOfOperations", ignore = true)
  @Mapping(target = "sectors", ignore = true)
  @Mapping(target = "tags", ignore = true)

  public abstract Company overviewCompanyProfileDtoToCompany(@MappingTarget Company company,
      OverviewCompanyProfileDto dto);


  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "company", source = "dto")
  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertTimestampToDate")
  public abstract Deal companySizeDtoToDeal(@MappingTarget Deal deal, CompanySizeDto dto);


  @Mapping(target = "sellers", ignore = true)
  @Mapping(target = "interestedLPs", ignore = true)
  @Mapping(target = "singleCountryInvest", ignore = true)
  @Mapping(target = "company.equityCapitalRepresentative", source = "equityCapitalRepresentative")
  @Mapping(target = "company.expectedInvestmentDate", source = "expectedInvestmentDate")
  public abstract Deal dealInfoDtoToDeal(@MappingTarget Deal deal, DealInfoDto dto);


  @Mapping(target = "officersAndDirectorsInfo", source = "officersAndDirectors")
  @Mapping(target = "mainTerms", ignore = true)
  @Mapping(target = "company.businessDescription", source = "businessDescription")
  @Mapping(target = "company.shareholdingText", source = "shareholdingText")
  @Mapping(target = "company.keyStakeholders", source = "keyStakeholders")
  public abstract Deal overviewMainTermsDtoToDeal(@MappingTarget Deal deal,
      OverviewMainTermsDto dto);


  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "icApprovals", ignore = true)
  public abstract Deal overviewIcApprovalDtoToDeal(@MappingTarget Deal deal,
      OverviewIcApprovalDto dto);


  public abstract Deal multiplesDtoToDeal(@MappingTarget Deal deal, MultiplesDto dto);


  @Mapping(target = "company.office", source = "office")
  @Mapping(target = "firstInvestment", source = "firstInvestmentEntity")
  @Mapping(target = "coInvestments", source = "coInvestmentEntities")
  public abstract Deal mainInformationsDtoToDeal(@MappingTarget Deal deal, MainInformationsDto dto);


  @Mapping(target = "id", ignore = true)
  @Mapping(target = "investmentEntity", ignore = true)
  protected abstract InvestmentEntity investmentEntityDtoToInvestmentEntity(
      @MappingTarget InvestmentEntity investmentEntity,
      InvestmentEntityDto investmentEntityDto);

  protected List<InvestmentEntity> investmentEntityDtoListToInvestmentEntityList(
      @MappingTarget List<InvestmentEntity> investmentEntities,
      List<InvestmentEntityDto> investmentEntitiesDto) {
    investmentEntities.forEach(investmentEntity -> {
      InvestmentEntityDto investmentEntitydto = investmentEntitiesDto.stream()
          .filter(
              investmentEntityDto -> investmentEntityDto.getId() != null && investmentEntityDto.getId().equals(investmentEntity.getId()))
          .findFirst().orElse(null);
      investmentEntityDtoToInvestmentEntity(investmentEntity, investmentEntitydto);
    });
    return investmentEntities;
  }


  @Mapping(target = "company.anticipatedOwnership", source = "anticipatedOwnership")
  public abstract Deal cashInOutDtoToDeal(@MappingTarget Deal deal, CashInOutDto dto);


  @Named("getOverviewMainTermsDtoFromDeal")
  protected OverviewMainTermsDto getOverviewMainTermsDtoFromDeal(Deal deal) {
    if (deal.getMainTerms() != null && deal.getMainTerms().size() > 0) {
      List<MainTermDto> mainTerms = new ArrayList<>();
      for (MainTerm mainTerm1 : deal.getMainTerms()) {
        MainTermDto mainTerm = dealCompanyParametersMapper.mainTermToMainTermDto(mainTerm1);

        mainTerms.add(mainTerm);
      }
      OverviewMainTermsDto overview = new OverviewMainTermsDto();
      overview.getMainTerms().addAll(mainTerms);
      return overview;
    }
    return null;
  }

  @Named("getSectorsFromDeal")
  protected List<GICSDto> getSectorsFromDeal(Deal deal) {
    if (deal.getCompany() == null) {
      return new ArrayList<>();
    }
    return deal.getCompany().getSectorsParticipation().stream().map(GICSParticipation::getSector)
        .map(gICSMapper::gicsToGICSDto).collect(Collectors.toList());
  }

  @Named("getCompanySectorsFromDeal")
  protected List<GICSDto> getCompanySectorsFromDeal(Deal deal) {
    if (deal.getCompany() == null) {
      return new ArrayList<>();
    }
    return deal.getCompany().getCompanySector().stream()
        .map(gICSMapper::gicsToGICSDto).collect(Collectors.toList());
  }

}
