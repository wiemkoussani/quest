package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.deal.IcApproval;
import com.africinvest.erp.domain.deal.MainTerm;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.IcApprovalDto;
import com.africinvest.erp.dto.deal.MainTermDto;
import com.africinvest.erp.dto.deal.overview.OverviewMainTermsDto;
import com.africinvest.erp.dto.dealAndCompanyOpportunity.DealOpportunityDto;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {
    InvestmentEntityMapper.class,
    ParameterMapper.class,
    CurrencyMapper.class,
    AfricinvestEntityMapper.class,
    CompanyOpportunityMapper.class,
    DealMapper.class,
    CommonMapperService.class,
    SubmittedFormMapper.class, SPVMapper.class,
    ICApprovalMapper.class,
    DealSourceMapper.class,
    LocationMapper.class

})
public abstract class DealOpportunityMapper {

  @Autowired
  ICApprovalMapper icApprovalMapper;

  @Autowired
  DealCompanyParametersMapper dealCompanyParametersMapper;

  @Mapping(target = "investmentType", ignore = true)
  public abstract DealOpportunityDto dealOpportunityToDealOpportunityDto(DealOpportunity dealOpportunity);

  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "coInvIcApprovalDate", source = "coInvIcApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "investmentTypeParameter", source = "investmentType")
  @Mapping(target = "firstInvestment", source = "firstInvestmentEntity")
  @Mapping(target = "submittedForm", source = "customDealOverview")
  @Mapping(target = "allctCrit", source = "allocationCriteria")
  @Mapping(target = "icApprovals", ignore = true)
  @Mapping(target = "mainTerms", ignore = true)
  @Mapping(target = "keyFigures", ignore = true)
  @Mapping(target = "company", ignore = true)
  @Mapping(target = "investmentType", ignore = true)
  @Mapping(target = "name", ignore = true)
  public abstract DealOpportunity dealDetailsDtoToDealOpportunity(DealDetailsDto dealDetailsDto);

  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "coInvIcApprovalDate", source = "coInvIcApprovalDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "investmentType", source = "investmentTypeParameter")
  @Mapping(target = "firstInvestmentEntity", source = "firstInvestment")
  @Mapping(target = "allocationCriteria", source = "allctCrit")
  @Mapping(target = "overviewMainTerms", source = "deal", qualifiedByName = "getOverviewMainTermsDtoFromDeal")
  @Mapping(target = "customDealOverview", source = "submittedForm")
  @Mapping(target = "customKeyFigures", source = "customKeyFigures")
  @Mapping(target = "customValuationAtEntry", source = "customValuationAtEntry")
  @Mapping(target = "customDealInfo", source = "customDealInfo")
  @Mapping(target = "confidential", ignore = true)
  @Mapping(target = "keyFigures", ignore = true)
  @Mapping(target = "mainTerms", ignore = true)
  @Mapping(target = "companyDetails", source = "companyOpportunity")
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "icApprovals", source = "icApprovals", qualifiedByName = "icApprovalListToIcApprovalSet")
  @Mapping(target = "countriesOfOperations", source = "companyOpportunity.countriesParticipationOfOperations")
  public abstract DealDetailsDto dealOpportunityToDealDetailsDto(DealOpportunity deal);

  @Named("getOverviewMainTermsDtoFromDeal")
  protected OverviewMainTermsDto getOverviewMainTermsDtoFromDeal(DealOpportunity deal) {
    if (deal.getMainTerms() != null && !deal.getMainTerms().isEmpty()) {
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

  @Named("icApprovalListToIcApprovalSet")
  protected Set<IcApprovalDto> icApprovalListToIcApprovalSet(List<IcApproval> icApprovalList) {
    Set<IcApprovalDto> icApprovalSet = new HashSet<>();
    for (IcApproval icApproval : icApprovalList) {
      IcApprovalDto icApprovalDto = new IcApprovalDto();
      icApprovalDto = icApprovalMapper.icApprovalToIcApprovalDto(icApproval);
      icApprovalSet.add(icApprovalDto);
    }
    return icApprovalSet;
  }
}
