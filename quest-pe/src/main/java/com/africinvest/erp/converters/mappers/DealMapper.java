package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.deal.overview.*;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.repository.deal.InvestmentEntityRepository;
import com.africinvest.erp.repository.deal.InvestmentTypeParameterRepository;
import com.africinvest.erp.views.DealView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

@Mapper(config = GlobalMapperConfig.class,
    uses = {AIUserMapper.class,
        ParameterMapper.class,
        CurrencyMapper.class,
        AfricinvestEntityMapper.class,
        SubmittedFormMapper.class,
        CommonMapperService.class,
        SPVMapper.class,
        DealCompanyParametersMapper.class,
        DealStakeholderMapper.class,
        DealSourceMapper.class,
        InvestmentEntityMapper.class,
        WorkflowDefinitionMapper.class,
        CompanyMapper.class,
            GICSMapper.class
    })
public abstract class DealMapper {

  @Autowired
  protected InvestmentTypeParameterRepository investmentTypeParameterRepository;
  @Autowired
  protected InvestmentEntityRepository investmentEntityRepository;
  @Autowired
  protected ParameterMapper parameterMapper;
  @Autowired
  InvestmentEntityMapper investmentEntityMapper;
  @Autowired
  private FollowOnDealMapper followOnDealMapper;


  @Mapping(target = "investmentTypeParameter", source = "dto", qualifiedByName = "getInvestmentTypeParameterFromDealDto")
  @Mapping(target = "investmentType", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "officersAndDirectorsInfo", source = "officersAndDirectors")
  public abstract Deal dealDtoToDeal(DealDto dto);


  @Mapping(target = "dealStatus",     source = "process.currentStatus.name")
  @Mapping(target = "investmentType", source = "investmentTypeParameter.investmentType")
  @Mapping(target = "country",        source = "company.fullAddress.country.genericName")
  @Mapping(target = "status",         expression = "java(deal.getCompany() != null && deal.getCompany().getDynamicCompanyStatus() != null ? deal.getCompany().getDynamicCompanyStatus().name() : null)")
  @Mapping(target = "fund",           source = "firstInvestment.investmentEntity.shortName")
  @Mapping(target = "cofunds",        source = "deal", qualifiedByName = "cofundNames")
  @Mapping(target = "stakeholders",   source = "stakeholders")
  public abstract DealCompanyOverviewModelDTO dealToDealCompanyOverviewModelDto(Deal deal);

//  @Mapping(target = "name", source = "name.summary.name")
//  @Mapping(target = "role", source = "role.value")
//  public abstract StakeholderModelDto stakeholderToStakeholderModelDto(Stakeholder stakeholder);
//
//  public abstract List<StakeholderModelDto> stakeholdersToStakeholderModelDtoList(List<Stakeholder> stakeholders);

  @Named("cofundNames")
  public List<String> cofundNames(Deal deal) {
    if (deal.getCoInvestments() == null) return List.of();
    return deal.getCoInvestments().stream()
            .filter(ci -> ci.getInvestmentEntity() != null)
            .map(ci -> ci.getInvestmentEntity().getShortName())
            .toList();
  }

  @Mapping(target = "businessDescription",          source = "company.businessDescription")
  @Mapping(target = "soughtTransaction",            source = "soughtTransaction")
  @Mapping(target = "descriptionApprovedTransaction", source = "descriptionApprovedTransaction")
  @Mapping(target = "useOfFunds",                   source = "useOfFunds")
  @Mapping(target = "investmentThesis",             source = "investmentThesis")
  @Mapping(target = "impactThesis",                 source = "impactThesis")
  @Mapping(target = "sourcingContext",              source = "sourcingContext")
  @Mapping(target = "identifiedRisk",               source = "identifiedRisk")
  @Mapping(target = "shareholdingText",             source = "company.shareholdingText")
  @Mapping(target = "kpis",                         source = "kpis")
  @Mapping(target = "keyStakeholders",              source = "company.keyStakeholders")
  @Mapping(target = "officersAndDirectorsInfo",     source = "officersAndDirectorsInfo")
  @Mapping(target = "shareholdersAgr",              source = "shareholdersAgr")
  @Mapping(target = "loanAgr",                      source = "loanAgr")
  @Mapping(target = "mainTerms",                    source = "mainTerms")
  public abstract OverviewMainTermsModelDTO dealToOverviewMainTermsModelDto(Deal deal);

  @Mapping(target = "value",     source = "value")
  @Mapping(target = "parameter", source = "mainTermParameter.value")
  public abstract MainTermModelDTO mainTermToMainTermModelDto(MainTerm mainTerm);

  public abstract List<MainTermModelDTO> mainTermsToMainTermModelDtoList(List<MainTerm> mainTerms);

  @Mapping(target = "subInstrumentType", source = "subInstrumentType.value")
  @Mapping(target = "lcyValue",          source = "lcyValue")
  @Mapping(target = "fcyValue",          source = "fcyValue")
  public abstract SubIcApprovalModelDTO subIcApprovalToSubIcApprovalModelDto(SubIcApproval subIcApproval);

  public abstract Set<SubIcApprovalModelDTO> subIcApprovalsToSubIcApprovalModelDtoSet(Set<SubIcApproval> subIcApprovals);

  @Mapping(target = "instrumentType", source = "instrumentType.value")
  @Mapping(target = "lcyValue",       source = "lcyValue")
  @Mapping(target = "fcyValue",       source = "fcyValue")
  @Mapping(target = "coIcApproval",   source = "coIcApproval")
  @Mapping(target = "fund",           source = "fund.shortName")
  @Mapping(target = "subIcApprovals", source = "subIcApprovals")
  public abstract IcApprovalModelDTO icApprovalToIcApprovalModelDto(IcApproval icApproval);

  public abstract List<IcApprovalModelDTO> icApprovalsToIcApprovalModelDtoList(List<IcApproval> icApprovals);

  @Mapping(target = "icApproval",       source = "icApproval")
  @Mapping(target = "icApprovalDate",   source = "icApprovalDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "eqLcy",            source = "eqLcy")
  @Mapping(target = "eqFcy",            source = "eqFcy")
  @Mapping(target = "quasiEqLcy",       source = "quasiEqLcy")
  @Mapping(target = "quasiEqFcy",       source = "quasiEqFcy")
  @Mapping(target = "coInvEqLcy",       source = "coInvEqLcy")
  @Mapping(target = "coInvQuasiEqLcy",  source = "coInvQuasiEqLcy")
  @Mapping(target = "coInvEqFcy",       source = "coInvEqFcy")
  @Mapping(target = "coInvQuasiEqFcy",  source = "coInvQuasiEqFcy")
  @Mapping(target = "icApprovals",      source = "icApprovals")
  public abstract OverviewIcApprovalModelDTO dealToOverviewIcApprovalModelDto(Deal deal);
  @Mapping(target = "investmentType", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "investmentTypeParameter", source = "investmentType")
  public abstract Deal dealGridDtoToDeal(DealGridDto dto);

  @Mapping(target = "investmentType", source = "investmentTypeParameter")
  @Mapping(target = "status", source = "dynamicLifeCycle.workflowInstance.currentStatus.label")
  public abstract DealDto dealToDealDto(Deal deal);


  public abstract DealDataModelDto dealToDealDataModelDto(Deal deal);

  public abstract Deal dataModelDtoToDeal(DealDataModelDto dto);

  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "coInvIcApprovalDate", source = "coInvIcApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "investmentType", ignore = true)
  @Mapping(target = "investmentTypeParameter", source = "investmentType")
  @Mapping(target = "currentFollowOnDeal", source = "dto", qualifiedByName = "getFollowOnDealFromDealDetailsDto")
  @Mapping(target = "firstInvestment", source = "dto", qualifiedByName = "getFirstInvestmentFromDealDetailsDto")
  @Mapping(target = "submittedForm", source = "customDealOverview")
  @Mapping(target = "allctCrit", source = "allocationCriteria")
  @Mapping(target = "icApprovals", ignore = true)
  @Mapping(target = "mainTerms", ignore = true)
  @Mapping(target = "keyFigures", ignore = true)
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "company", ignore = true)
  @Mapping(target = "dealLead", ignore = true)

  public abstract Deal dealDetailsDtoToDeal(DealDetailsDto dto);


  public void setOriginalCompanyFields(Company originalCompany, Company convertedCompany) {
    if (originalCompany.getAuditors() != null) {
      convertedCompany.setAuditors(originalCompany.getAuditors());
    }
    convertedCompany.setContacts(originalCompany.getContacts());
    convertedCompany.setEAndgCategory(originalCompany.getEAndgCategory());
    convertedCompany.setTags(originalCompany.getTags());
    convertedCompany.setCompanyOwners(originalCompany.getCompanyOwners());
    convertedCompany.setDynamicCompanyStatus(originalCompany.getDynamicCompanyStatus());
    convertedCompany.setAfricinvestSector(originalCompany.getAfricinvestSector());
    convertedCompany.setFicheESG(originalCompany.getFicheESG());
    convertedCompany.setCategory(originalCompany.getCategory());
  }


  public Deal dealCompanyOverviewDtoToDeal(DealCompanyOverviewDto dto) {
    Deal deal = new Deal();
    deal = dealCompanyOverviewDtoToDeal(dto, deal);
    deal = mainInformationsDtoToDeal(dto.getMainInformations(), deal);
    deal = overviewMainTermsDtoToDeal(dto.getOverviewMainTerms(), deal);
    deal = dealInfoDtoToDeal(dto.getDealInfo(), deal);
    deal = overviewIcApprovalDtoToDeal(dto.getOverviewIcApproval(), deal);
    deal = multiplesDtoToDeal(dto.getMultiples(), deal);
    return deal;
  }


  @Mapping(target = "cashInAmount", source = "cashInOut.cashInAmount")
  @Mapping(target = "cashOutAmount", source = "cashInOut.cashOutAmount")
  @Mapping(target = "investmentTypeParameter", source = "investmentType")
  @Mapping(target = "investmentType", ignore = true)
  @Mapping(target = "followOnDeals", ignore = true)
  @Mapping(target = "dropboxLink", source = "companyProfile.dropboxLink")
  @Mapping(target = "asOfDate", source = "companySize.asOfDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "currentFollowOnDeal", source = "dto", qualifiedByName = "getFollowOnDealFromDealCompanyOverviewDto")
  @Mapping(target = "keyFigures", source = "companySize.keyFigures")
  @Mapping(target = "cofunds", ignore = true)
  protected abstract Deal dealCompanyOverviewDtoToDeal(DealCompanyOverviewDto dto,
      @MappingTarget Deal deal);

  @Mapping(target = "firstInvestment", source = "firstInvestmentEntity")
  protected abstract Deal mainInformationsDtoToDeal(MainInformationsDto mainInformationsDto,
      @MappingTarget Deal deal);


  @Mapping(target = "officersAndDirectorsInfo", source = "officersAndDirectors")
  protected abstract Deal overviewMainTermsDtoToDeal(OverviewMainTermsDto overviewMainTermsDto,
      @MappingTarget Deal deal);


  @Mapping(target = "sellers", ignore = true)
  @Mapping(target = "comments", ignore = true)
  @Mapping(target = "interestedLPs", ignore = true)
  @Mapping(target = "customDealInfo", ignore = true)
  @Mapping(target = "singleCountryInvest", ignore = true)
  protected abstract Deal dealInfoDtoToDeal(DealInfoDto dealInfoDto,
      @MappingTarget Deal deal);


  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "icApprovals", ignore = true)
  protected abstract Deal overviewIcApprovalDtoToDeal(OverviewIcApprovalDto overviewIcApprovalDto,
      @MappingTarget Deal deal);


  @Mapping(target = "sales", ignore = true)
  @Mapping(target = "customValuationAtEntry", ignore = true)
  protected abstract Deal multiplesDtoToDeal(MultiplesDto multiplesDto,
      @MappingTarget Deal deal);


  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "firstInvestment", source = "firstInvestmentEntity")
  @Mapping(target = "id", ignore = true)
  public abstract Deal dealFieldsValidationDtoToDeal(DealFieldsValidationDto dto,
      @MappingTarget Deal deal);

  @Mapping(target = "deal", ignore = true)
  @Mapping(target = "heldDate", source = "heldDate", qualifiedByName = "convertLocalDateToTimestamp")
  public abstract HeldHistoryDto heldHistoryToHeldHistoryDto(HeldHistory heldHistory);


  @Mapping(target = "deal", ignore = true)
  @Mapping(target = "heldDate", source = "heldDate", qualifiedByName = "convertTimestampToLocalDate")
  public abstract HeldHistory heldHistoryDtoToHeldHistory(HeldHistoryDto dto);

  @Named("getInvestmentTypeParameterFromDealDto")
  protected InvestmentTypeParameter getInvestmentTypeParameterFromDealDto(DealDto dto) {
    if (dto.getInvestmentType() != null) {
      return parameterMapper.investmentTypeDtoToInvestmentTypeParameter(dto.getInvestmentType());
    } else {
      return investmentTypeParameterRepository.findInvestmentTypeParameterByInvestmentTypeAndActiveTrue(
          DealTypeEnum.INITIALINV);
    }
  }

  @Named("getFirstInvestmentFromDealDetailsDto")
  protected InvestmentEntity getFirstInvestmentFromDealDetailsDto(DealDetailsDto dto) {
    if (dto.getFirstInvestmentEntity() != null) {
      InvestmentEntity firstInvestment = investmentEntityMapper.investmentEntityDtoToInvestmentEntity(
          dto.getFirstInvestmentEntity());
      firstInvestment = investmentEntityRepository.save(firstInvestment);
      return firstInvestment;
    } else {
      return null;
    }
  }


  @Named("getFollowOnDealFromDealDetailsDto")
  protected FollowOnDeal getFollowOnDealFromDealDetailsDto(DealDetailsDto dto) {
    if (dto.isHasFollowOn() && dto.getFollowOnDeal() != null) {
      return followOnDealMapper.followOnDealDtoToFollowOnDeal(dto.getFollowOnDeal());
    } else {
      return null;
    }
  }

  @Named("getFollowOnDealFromDealCompanyOverviewDto")
  protected FollowOnDeal getFollowOnDealFromDealCompanyOverviewDto(DealCompanyOverviewDto dto) {
    if (dto.isHasFollowOn() && dto.getFollowOnDeal() != null) {
      return followOnDealMapper.followOnDealDtoToFollowOnDeal(dto.getFollowOnDeal());
    } else {
      return null;
    }
  }

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "firstInvestment", ignore = true)
  @Mapping(target = "secondInvestment", ignore = true)
  @Mapping(target = "company", ignore = true)
  @Mapping(target = "mainTerms", ignore = true)
  public abstract void dealToDealOpportunity(@MappingTarget DealOpportunity dealOpportunity, Deal deal);

  @Mapping(target = "firstInvestment", source = "investments.firstInvestment")
  @Mapping(target = "secondInvestment", source = "investments.secondInvestment")
  @Mapping(target = "investmentType", ignore = true)
  public abstract DealOpportunity dealDtoToDealOpportunity(DealDto dto);

  @Mapping(target = "investmentTypeParameter", ignore = true)
  public abstract Deal dealViewDtoToDeal(DealView dealView);

  @Mapping(target = "id", ignore = true)
  public abstract HeldHistory copyHeldHistory(HeldHistory heldHistory);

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

  @Mapping(target = "name", source = "dealName")
  @Mapping(target = "company", source = "company.name")
  @Mapping(target = "fund", source = "firstInvestment.investmentEntity.name")
  @Mapping(target = "operationType", source = "operationType.value")
  @Mapping(target = "investmentType", source = "investmentTypeParameter.value")
  @Mapping(target = "totalDealSize", source = "firstInvestment.investmentSize")
  @Mapping(target = "currency", source = "currency.name")
  @Mapping(target = "dealStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus.label")
  @Mapping(target = "dead", source = "process.currentStatus.dead")
  @Mapping(target = "onHold", source = "process.currentStatus.onHold")
  @Mapping(target = "office", source = "company.office.officeName")

  public abstract DealDetailsModelDTO dealToDealDetailsModelDTO(Deal deal);

  @Mapping(target = "company", source = "company.name")
  @Mapping(target = "fund", source = "firstInvestment.investmentEntity.name")
  @Mapping(target = "dealStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus.label")
  @Mapping(target = "investmentType", source = "investmentTypeParameter.value")
  @Mapping(target = "name", source = "dealName")
  @Mapping(target = "sectors", source = "company",qualifiedByName = "getCompanySectorNames")
  @Mapping(target = "country", source = "company.fullAddress.country", qualifiedByName = "mapCountryName")
  @Mapping(target = "totalDealSize", source = "firstInvestment.investmentSize")
  @Mapping(target = "currency", source = "currency.name")
  @Mapping(target = "office", source = "company.office.officeName")

  public abstract DealMiniModelDTO dealToDealMiniModelDTO(Deal deal);

  @Named("mapCountryName")
  public String mapCountryName(Location location) {
    if (location == null) return null;

    if (location instanceof Country country) {
      return country.getName();
    }

    return location.getGenericName();
  }
}
