package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.GICSParticipation;
import com.africinvest.erp.domain.commons.LocationParticipation;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.deal.IcApproval;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.deal.MainTerm;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TaskFormCompanyFields;
import com.africinvest.erp.domain.workflow.TaskFormDealFields;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.IcApprovalDto;
import com.africinvest.erp.dto.deal.InvestmentEntityDto;
import com.africinvest.erp.dto.deal.MainTermDto;
import com.africinvest.erp.dto.deal.overview.OverviewMainTermsDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.repository.commons.GICSParticipationRepository;
import com.africinvest.erp.repository.commons.LocationParticipationRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateRepository;
import com.africinvest.erp.repository.deal.IcApprovalRepository;
import com.africinvest.erp.repository.deal.InvestmentEntityRepository;
import com.africinvest.erp.repository.deal.MainTermsRepository;
import com.africinvest.erp.repository.parameter.CurrencyRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;


@Mapper(config = GlobalMapperConfig.class, uses = {
    CommonMapperService.class,
    ParameterMapper.class,
    AfricinvestEntityMapper.class,
    GICSMapper.class,
    DealCompanyMapper.class,
    CurrencyMapper.class,
    LocationMapper.class,
    DocumentMapper.class,
    AIUserMapper.class,
    DealCompanyMapper.class,
    DealCompanyParametersMapper.class,
    SPVMapper.class,
    AddressMapper.class,
    DealSourceMapper.class,
    ICApprovalMapper.class,
    SubmittedFormMapper.class,
    InvestmentEntityMapper.class
})
public abstract class TaskFormFieldsMapper {

  @Autowired
  private AIUserRepository aiUserRepository;
  @Autowired
  private CurrencyRepository currencyRepository;
  @Autowired
  private InvestmentEntityMapper investmentEntityMapper;
  @Autowired
  private InvestmentEntityRepository investmentEntityRepository;
  @Autowired
  private MainTermsRepository mainTermsRepository;
  @Autowired
  private DealCompanyParametersMapper dealCompanyParametersMapper;
  @Autowired
  private ISubmittedFormService submittedFormService;
  @Autowired
  private GICSMapper gicsMapper;
  @Autowired
  private GICSParticipationRepository gicsParticipationRepository;
  @Autowired
  private LocationMapper locationMapper;
  @Autowired
  private LocationParticipationRepository locationParticipationRepository;
  @Autowired
  private CompanyKeyDateRepository companyKeyDateRepository;
  @Autowired
  private ICApprovalMapper icApprovalMapper;
  @Autowired
  private IcApprovalRepository icApprovalRepository;

  @Mapping(target = "id", source = "dealId")
  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "coInvIcApprovalDate", source = "coInvIcApprovalDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "cashOut", source = "cashOutAmount", qualifiedByName = "setDealDetailsCashInOut")
  @Mapping(target = "cashIn", source = "cashInAmount", qualifiedByName = "setDealDetailsCashInOut")
  @Mapping(target = "firstInvestmentEntity", source = "firstInvestment")
  @Mapping(target = "secondInvestmentEntity", source = "secondInvestment")
  @Mapping(target = "overviewMainTerms", source = "mainTerms", qualifiedByName = "setOverviewMainTermsDto")
  @Mapping(target = "allocationCriteria", source = "allctCrit")
  @Mapping(target = "coInvestmentEntities", source = "coInvestments")
  public abstract DealDetailsDto taskFormDealFieldsToDealDetailsDto(TaskFormDealFields taskFormDealFields);

  @Mapping(target = "dealId", source = "id")
  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "coInvIcApprovalDate", source = "coInvIcApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "cashOut", source = "cashOutAmount", qualifiedByName = "isNotNull")
  @Mapping(target = "cashIn", source = "cashInAmount", qualifiedByName = "isNotNull")
  @Mapping(target = "dealOwners", source = "dealOwners", qualifiedByName = "setDealOrCompanyOwners")
  @Mapping(target = "currency", source = "currency", qualifiedByName = "setDealCurrency")
  @Mapping(target = "firstInvestment", source = "firstInvestmentEntity", qualifiedByName = "setInvestmentEntity")
  @Mapping(target = "secondInvestment", source = "secondInvestmentEntity", qualifiedByName = "setInvestmentEntity")
  @Mapping(target = "coInvestments", source = "coInvestmentEntities", qualifiedByName = "setInvestmentEntity")
  @Mapping(target = "icApprovals", source = "icApprovals", qualifiedByName = "setIcApprovals")
  @Mapping(target = "mainTerms", source = "overviewMainTerms", qualifiedByName = "setOverviewMainTerms")
  @Mapping(target = "customKeyFigures", source = "customKeyFigures", qualifiedByName = "setCustomFields")
  @Mapping(target = "customValuationAtEntry", source = "customValuationAtEntry", qualifiedByName = "setCustomFields")
  @Mapping(target = "customDealInfo", source = "customDealInfo", qualifiedByName = "setCustomFields")
  @Mapping(target = "customDealOverview", source = "customDealOverview", qualifiedByName = "setCustomFields")
  @Mapping(target = "allctCrit", source = "allocationCriteria")
  public abstract TaskFormDealFields dealDetailsDtoToTaskFormDealFields(DealDetailsDto relatedDealInfos);

  @Mapping(target = "id", source = "companyId")
  @Mapping(target = "companyDescription", source = "description")
  @Mapping(target = "incorporationDate", source = "incorporationDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "dateOfStartOfActivity", source = "dateOfStartOfActivity", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "sectors", source = "sectorsParticipation")
  @Mapping(target = "countriesOfOperations", source = "countriesParticipationOfOperations")
  @Mapping(target = "companyLogo", source = "logo")
  @Mapping(target = "groupIndustry", source = "companyGroupIndustry")
  public abstract CompanyDetailsDto taskFormCompanyFieldsToCompanyDetailsDto(TaskFormCompanyFields taskFormCompanyFields);

  @Mapping(target = "companyId", source = "id")
  @Mapping(target = "description", source = "companyDescription")
  @Mapping(target = "incorporationDate", source = "incorporationDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "dateOfStartOfActivity", source = "dateOfStartOfActivity", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "sectorsParticipation", source = "sectors", qualifiedByName = "setCompanySectors")
  @Mapping(target = "companyOwners", source = "companyOwners", qualifiedByName = "setDealOrCompanyOwners")
  @Mapping(target = "countriesParticipationOfOperations", source = "countriesOfOperations", qualifiedByName = "setCountriesOfOperations")
  @Mapping(target = "logo", source = "companyLogo")
  @Mapping(target = "companyKeys", source = "companyKeys", qualifiedByName = "setCompanyKeyDates")
  @Mapping(target = "companyGroupIndustry", source = "groupIndustry")
  public abstract TaskFormCompanyFields companyDetailsDtoToTaskFormCompanyFields(CompanyDetailsDto relatedCompanyInfos);

  @Named("setDealDetailsCashInOut")
  public boolean setDealDetailsCashOut(Double amount) {
    return amount != null;
  }

  @Named("setOverviewMainTermsDto")
  public OverviewMainTermsDto setOverviewMainTermsDto(Set<MainTerm> mainTerms) {
    OverviewMainTermsDto overview = new OverviewMainTermsDto();
    if (mainTerms != null && !mainTerms.isEmpty()) {
      List<MainTermDto> mainTermDtos = new ArrayList<>();
      for (MainTerm mainTerm : mainTerms) {
        mainTermDtos.add(dealCompanyParametersMapper.mainTermToMainTermDto(mainTerm));
      }
      overview.getMainTerms().addAll(mainTermDtos);
    }
    return overview;
  }

  @Named("setDealOrCompanyOwners")
  public Set<AIUser> setDealOrCompanyOwners(Set<AIUserDto> aiUserDtoSet) {
    if (aiUserDtoSet != null) {
      return new HashSet<>(aiUserRepository.findByIdIn(aiUserDtoSet.stream().map(AIUserDto::getId).toList()));
    }
    return null;
  }


  @Named("setDealCurrency")
  public Currency setDealCurrency(CurrencyDto currencyDto) {
    if (currencyDto != null) {
      return currencyRepository.findById(currencyDto.getId()).orElse(null);
    }
    return null;
  }

  @Named("setInvestmentEntity")
  public InvestmentEntity setInvestmentEntity(InvestmentEntityDto investmentEntityDto) {
    if (investmentEntityDto != null) {
      InvestmentEntity investment = investmentEntityMapper.investmentEntityDtoToInvestmentEntity(investmentEntityDto);
      investment.setId(null);
      investment = investmentEntityRepository.save(investment);
      return investment;
    }
    return null;
  }

  @Named("setIcApprovals")
  public Set<IcApproval> setIcApprovals(Set<IcApprovalDto> icApprovalDtos) {
    if (icApprovalDtos != null && !icApprovalDtos.isEmpty()) {
      Set<IcApproval> icApprovals = new HashSet<>();
      for (IcApprovalDto icApproval : icApprovalDtos) {
        IcApproval icApproval1 = icApprovalMapper.icApprovalDtoToIcApproval(icApproval);
        icApproval1.setId(null);
        if (!icApproval1.getSubIcApprovals().isEmpty()) {
          icApproval1.getSubIcApprovals()
              .forEach(subIcApproval -> subIcApproval.setId(null));
        }
        icApproval1 = icApprovalRepository.save(icApproval1);
        icApprovals.add(icApproval1);
      }
      return icApprovals;
    }
    return new HashSet<>();
  }

  @Named("setOverviewMainTerms")
  public Set<MainTerm> setOverviewMainTerms(OverviewMainTermsDto overviewMainTerms) {
    if (overviewMainTerms != null
        && overviewMainTerms.getMainTerms() != null
        && !overviewMainTerms.getMainTerms().isEmpty()) {
      Set<MainTerm> mainTerms = new HashSet<>();
      for (MainTermDto mainTerm1 : overviewMainTerms.getMainTerms()) {
        MainTerm mainTerm = dealCompanyParametersMapper.mainTermDtoToMainTerm(mainTerm1);
        mainTerm.setId(null);
        mainTerm = mainTermsRepository.save(mainTerm);
        mainTerms.add(mainTerm);
      }
      return mainTerms;
    }
    return new HashSet<>();
  }

  @Named("setCompanySectors")
  public List<GICSParticipation> setCompanySectors(List<GICSParticipationDto> sectorDtos) {
    if (sectorDtos != null) {
      List<GICSParticipation> sectors = new ArrayList<>();
      for (GICSParticipationDto sectorParticipationDto : sectorDtos) {
        GICSParticipation sectorParticipation = gicsMapper.gicsParticipationDtoToGICSParticipation(
            sectorParticipationDto);
        sectorParticipation = gicsParticipationRepository.save(sectorParticipation);
        sectors.add(sectorParticipation);
      }
      return sectors;
    }
    return new ArrayList<>();
  }

  @Named("setCountriesOfOperations")
  public List<LocationParticipation> setCountriesOfOperations(List<LocationParticipationDto> locationParticipationDtos) {
    if (locationParticipationDtos != null) {
      List<LocationParticipation> locations = new ArrayList<>();
      for (LocationParticipationDto locationParticipationDto : locationParticipationDtos) {
        LocationParticipation locationParticipation = locationMapper.locationParticipationDtoToLocationParticipation(
            locationParticipationDto);
        locationParticipation = locationParticipationRepository.save(locationParticipation);
        locations.add(locationParticipation);
      }
      return locations;
    }
    return new ArrayList<>();
  }

  @Named("setCompanyKeyDates")
  public List<CompanyKeyDate> setCompanyKeyDates(List<CompanyKeyDateDto> companyKeyDateDtos) {
    if (companyKeyDateDtos != null) {
      List<CompanyKeyDate> companyKeyDateList = companyKeyDateDtos.stream()
          .map(key -> {
            CompanyKeyDate taskKey = dealCompanyParametersMapper.companyKeyDateDtoToCompanyKeyDate(key);
            taskKey.setId(null);
            return taskKey;
          }).toList();
      companyKeyDateRepository.saveAll(companyKeyDateList);
      return companyKeyDateList;
    }
    return new ArrayList<>();
  }

  @Named("setCustomFields")
  public SubmittedForm setCustomFields(SubmittedFormDto submittedFormDto) {
    if (submittedFormDto != null) {
      return submittedFormService.copySubmittedForm(submittedFormDto);
    }
    return null;
  }
}
