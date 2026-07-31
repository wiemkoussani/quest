package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.deal.FollowOnDeal;
import com.africinvest.erp.dto.deal.DealCompanyOverviewDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.DealDto;
import com.africinvest.erp.dto.deal.FollowOnDealDto;
import com.africinvest.erp.dto.deal.overview.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(
    config = GlobalMapperConfig.class,
    uses = {
        ParameterMapper.class,
        AIUserMapper.class,
        SPVMapper.class,
        CurrencyMapper.class,
        AfricinvestEntityMapper.class,
        CommonMapperService.class,
        DealSourceMapper.class,
        FundMapper.class
    })

public interface FollowOnDealMapper {


  @Mapping(target = "investmentType", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "dealSources", ignore = true)
  @Mapping(target = "investmentTypeParameter", source = "investmentType")
  FollowOnDeal dealDtoToFollowOnDeal(DealDto dto);


  @Mapping(target = "investmentTypeParameter", source = "investmentType")
  @Mapping(target = "currentFollowOnDeal", source = "dto", qualifiedByName = "getFollowOnDealFromDealDetailsDto")
  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "coInvIcApprovalDate", source = "coInvIcApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "investmentType", ignore = true)
  @Mapping(target = "icApprovals", ignore = true)
  @Mapping(target = "customKeyFigures", ignore = true)
  @Mapping(target = "keyFigures", ignore = true)
  @Mapping(target = "mainTerms", ignore = true)
  @Mapping(target = "customValuationAtEntry", ignore = true)
  @Mapping(target = "customDealInfo", ignore = true)
  @Mapping(target = "company", ignore = true)
  @Mapping(target = "sellers", ignore = true)
  @Mapping(target = "documents", ignore = true)
  FollowOnDeal dealDetailsDtoToFollowOnDeal(DealDetailsDto dto);


  default FollowOnDeal dealCompanyOverviewDtoToFollowOnDeal(DealCompanyOverviewDto dto) {
    FollowOnDeal deal = new FollowOnDeal();
    deal = dealCompanyOverviewDtoToFollowOnDeal(dto, deal);
    deal = mainInformationsDtoToFollowOnDeal(dto.getMainInformations(), deal);
    deal = overviewMainTermsDtoToFollowOnDeal(dto.getOverviewMainTerms(), deal);
    deal = dealInfoDtoToFollowOnDeal(dto.getDealInfo(), deal);
    deal = overviewIcApprovalDtoToFollowOnDeal(dto.getOverviewIcApproval(), deal);
    deal = multiplesDtoToFollowOnDeal(dto.getMultiples(), deal);
    return deal;
  }


  @Mapping(target = "cashIn", source = "cashInOut.cashIn")
  @Mapping(target = "cashOut", source = "cashInOut.cashOut")
  @Mapping(target = "cashInAmount", source = "cashInOut.cashInAmount")
  @Mapping(target = "cashOutAmount", source = "cashInOut.cashOutAmount")
  @Mapping(target = "investmentTypeParameter", source = "investmentType")
  @Mapping(target = "investmentType", ignore = true)
  @Mapping(target = "followOnDeals", ignore = true)
  @Mapping(target = "dropboxLink", source = "companyProfile.dropboxLink")
  @Mapping(target = "asOfDate", source = "companySize.asOfDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "currentFollowOnDeal", source = "dto", qualifiedByName = "getFollowOnDealFromDealCompanyOverviewDto")
  @Mapping(target = "stakeholders", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "ticketSizeLCY", ignore = true)
  FollowOnDeal dealCompanyOverviewDtoToFollowOnDeal(DealCompanyOverviewDto dto,
      @MappingTarget FollowOnDeal deal);


  FollowOnDeal mainInformationsDtoToFollowOnDeal(MainInformationsDto mainInformationsDto,
      @MappingTarget FollowOnDeal deal);


  @Mapping(target = "mainTerms", ignore = true)
  FollowOnDeal overviewMainTermsDtoToFollowOnDeal(OverviewMainTermsDto overviewMainTermsDto,
      @MappingTarget FollowOnDeal deal);


  @Mapping(target = "sellers", ignore = true)
  @Mapping(target = "comments", ignore = true)
  @Mapping(target = "interestedLPs", ignore = true)
  @Mapping(target = "customDealInfo", ignore = true)
  @Mapping(target = "singleCountryInvest", ignore = true)
  FollowOnDeal dealInfoDtoToFollowOnDeal(DealInfoDto dealInfoDto,
      @MappingTarget FollowOnDeal deal);


  @Mapping(target = "icApprovalDate", source = "icApprovalDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "icApprovals", ignore = true)
  FollowOnDeal overviewIcApprovalDtoToFollowOnDeal(OverviewIcApprovalDto overviewIcApprovalDto,
      @MappingTarget FollowOnDeal deal);


  @Mapping(target = "sales", ignore = true)
  @Mapping(target = "customValuationAtEntry", ignore = true)
  FollowOnDeal multiplesDtoToFollowOnDeal(MultiplesDto multiplesDto,
      @MappingTarget FollowOnDeal deal);


  @Mapping(target = "icApprovalDate", ignore = true)
  FollowOnDeal followOnDealDtoToFollowOnDeal(FollowOnDealDto dto);


  @Mapping(target = "icApprovalDate", ignore = true)
  @Mapping(target = "turnover", source = "company.turnover")
  @Mapping(target = "ebitda", source = "company.ebitda")
  @Mapping(target = "dealStatus", source = "process.currentStatus.name")
  @Mapping(target = "onHold", source = "process.currentStatus.onHold")
  FollowOnDealDto followOnDealToFollowOnDealDto(FollowOnDeal deal);

  @Named("getFollowOnDealFromDealDetailsDto")
  default FollowOnDeal getFollowOnDealFromDealDetailsDto(DealDetailsDto dto) {
    if (dto.isHasFollowOn() && dto.getFollowOnDeal() != null) {
      return followOnDealDtoToFollowOnDeal(dto.getFollowOnDeal());
    } else {
      return null;
    }

  }

  @Named("getFollowOnDealFromDealCompanyOverviewDto")
  default FollowOnDeal getFollowOnDealFromDealCompanyOverviewDto(DealCompanyOverviewDto dto) {
    if (dto.isHasFollowOn() && dto.getFollowOnDeal() != null) {
      return followOnDealDtoToFollowOnDeal(dto.getFollowOnDeal());
    } else {
      return null;
    }

  }

}
