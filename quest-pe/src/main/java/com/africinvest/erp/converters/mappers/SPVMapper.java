package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.FinancialSPV;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.shareholding.ShareholdingSPV;
import com.africinvest.erp.domain.shareholding.ShareholdingSPVStats;
import com.africinvest.erp.dto.shareholding.ShareholderDto;
import com.africinvest.erp.dto.spv.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.ArrayList;
import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, DealMapper.class, AfricinvestEntityMapper.class, DocumentMapper.class,
    BankAccountMapper.class, ParameterMapper.class, CurrencyMapper.class})
public interface SPVMapper {

  @Mapping(target = "bankAccounts", ignore = true)
  @Mapping(target = "documents", ignore = true)
  SPV spvDetailsDtoToSPV(SPVDetailsDto spvDetailsDto);

  SPVDetailsDto spvToSPVDetailsDto(SPV spv);

  @Mapping(target = "dealsName", source = "deals", qualifiedByName = "dealListToDealNameList")
  SPVGridDto spvToSPVGridDto(SPV spv);

  @Named("dealListToDealNameList")
  default List<String> dealToDealShortName(List<Deal> dealList) {
    if (dealList != null) {
      return dealList.stream().map(Deal::getDealName).toList();
    } else {
      return new ArrayList<>();
    }
  }

  @Mapping(target = "name", source = "shortName")
  SPVNameDto spvToSPVNameDto(SPV spv);

  @Mapping(target = "shortName", source = "name")
  SPV spvNameDtoToSPV(SPVNameDto spvNameDto);

  @Mapping(target = "date", source = "date", qualifiedByName = "convertDateToTimestamp")
  ShareholderDto shareholdingSPVToShareHolderDto(ShareholdingSPV shareholdingSPV);

  @Mapping(target = "date", source = "date", qualifiedByName = "convertTimestampToDate")
  ShareholdingSPV shareholderDtoToShareholderSPV(ShareholderDto shareholderDto);

  FinancialSPVDto financialSPVToFinancialSPVDto(FinancialSPV financialSPV);

  @Mapping(target = "spv", ignore = true)
  @Mapping(target = "documents", ignore = true)
  FinancialSPV financialSPVDtoToFinancialSPV(FinancialSPVDto financialSPVDto);

  ShareholdingSPVStatsDto shareholdingSPVStatsToShareholdingSpvStatsDto(ShareholdingSPVStats shareholdingSPVStats);

  ShareholdingSPVStats shareholdingSPVStatsDtoToShareholdingSPVStats(ShareholdingSPVStatsDto shareholdingSPVStatsDto);
}
