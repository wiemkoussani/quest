package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.investor.FundShareholdingModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.shareholding.*;
import com.africinvest.erp.dto.fundRaising.FundShareholdingDto;
import com.africinvest.erp.dto.shareholding.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class})
public interface ShareholdingMapper {

  @Mapping(target = "shareholderDetails", source = "shareholderInfo")
  Shareholder shareholderDto2ToShareholder(ShareholderDto2 shareholderDto2);

  @Mapping(target = "shareholderInfo", source = "shareholderDetails")
  ShareholderDto2 shareholderToShareholderDto(Shareholder shareholder);

  List<ShareholderDto2> shareholdersListToShareholderDtoList(List<Shareholder> shareholdersList);

  List<ShareholdingEventDto> shareholdingEventListToShareholdingEventDtoList(List<ShareholdingEvent> shareholdingEventList);

  CapTableDTO captableToCapTableDto(CapTable captable);

  CapTable capTableDTOToCapTable(CapTableDTO capTableDTO);

  @Mapping(target = "newShareIssued", source = "shareholdingStat.newShareIssued")
  @Mapping(target = "preInvestmentValuation", source = "shareholdingStat.preInvestmentValuation")
  @Mapping(target = "preSharePrice", source = "shareholdingStat.preSharePrice")
  @Mapping(target = "preTotalShares", source = "shareholdingStat.preTotalShares")
  @Mapping(target = "postInvestmentValuation", source = "shareholdingStat.postInvestmentValuation")
  @Mapping(target = "postSharePrice", source = "shareholdingStat.postSharePrice")
  @Mapping(target = "postTotalShares", source = "shareholdingStat.postTotalShares")
  @Mapping(target = "totalSharesPercentage", source = "shareholdingRecords", qualifiedByName = "shareholdingRecordsTOTotalSharesPercentage")
  ShareholdingEventDto shareholdingEventToShareholdingEventDto(ShareholdingEvent shareholdingEvent);

  @Named("shareholdingRecordsTOTotalSharesPercentage")
  default Double shareholdingRecordsTOTotalSharesPercentage(List<ShareholdingRecord> shareholdingRecordList) {
    double totalPercentage = 0d;
    if (shareholdingRecordList != null) {
      for (ShareholdingRecord shareholdingRecord : shareholdingRecordList) {
        if (shareholdingRecord.getSharesPercentage() != null) {
          totalPercentage += shareholdingRecord.getSharesPercentage();
        }
      }
    }
    return totalPercentage;
  }

  @Mapping(target = "shareholdingStat.newShareIssued", source = "newShareIssued")
  @Mapping(target = "shareholdingStat.preInvestmentValuation", source = "preInvestmentValuation")
  @Mapping(target = "shareholdingStat.preSharePrice", source = "preSharePrice")
  @Mapping(target = "shareholdingStat.preTotalShares", source = "preTotalShares")
  @Mapping(target = "shareholdingStat.postInvestmentValuation", source = "postInvestmentValuation")
  @Mapping(target = "shareholdingStat.postSharePrice", source = "postSharePrice")
  @Mapping(target = "shareholdingStat.postTotalShares", source = "postTotalShares")
  ShareholdingEvent shareholdingEventDtoToShareholdingEvent(ShareholdingEventDto shareholdingEventDto);

  ShareholdingEventHeaderDto shareholdingEventHeaderToShareholdingEventHeaderDto(ShareholdingEventHeader shareholdingEventHeader);

  ShareholdingEventHeader shareholdingEventHeaderDtoToShareholdingEventHeader(ShareholdingEventHeaderDto shareholdingEventHeaderDto);

  List<ShareholdingSimpleParameterDto> shareholdingSimpleParameterListToShareholdingSimpleParameterDtoList(List<ShareholdingSimpleParameter> shareholdingSimpleParameterList);

  List<ShareholdingSimpleParameter> shareholdingSimpleParametersDtoListToShareholdingSimpleParameterList(List<ShareholdingSimpleParameterDto> shareholdingSimpleParametersDtoList);

  ShareholdingSimpleParameterDto shareholdingSimpleParameterToShareholdingSimpleParameterDto(ShareholdingSimpleParameter shareholdingSimpleParameter);

  ShareholdingSimpleParameter shareholdingSimpleParameterDtoToShareholdingSimpleParameter(ShareholdingSimpleParameterDto shareholdingSimpleParameterDto);

  List<ShareholdingCapitalIncreaseParameterDto> shareholdingCapitalIncreaseParameterListToShareholdingCapitalIncreaseParametersDtoList(List<ShareholdingCapitalIncreaseParameter> shareholdingCapitalIncreaseParameterList);

  List<ShareholdingCapitalIncreaseParameter> shareholdingCapitalIncreaseParameterDtoListToShareholdingCapitalIncreaseParameterList(List<ShareholdingCapitalIncreaseParameterDto> shareholdingCapitalIncreaseParameterDtoList);

  @Mapping(target = "amount", ignore = true)
  ShareholdingCapitalIncreaseParameterDto shareholdingCapitalIncreaseParameterToShareholdingCapitalIncreaseParametersDto(ShareholdingCapitalIncreaseParameter shareholdingCapitalIncreaseParameter);

  @Mapping(target = "amount", ignore = true)
  ShareholdingCapitalIncreaseParameter shareholdingCapitalIncreaseParameterDtoToShareholdingCapitalIncreaseParameter(ShareholdingCapitalIncreaseParameterDto shareholdingCapitalIncreaseParameterDto);

  List<ShareholdingRecordDto> shareholdingRecordListToShareholdingRecordDtoList(List<ShareholdingRecord> shareholdingRecordList);

  List<ShareholdingRecord> shareholdingRecordDtoListToShareholdingRecordList(List<ShareholdingRecordDto> shareholdingRecordDtoList);

  @Mapping(target = "shareholdingEvent", ignore = true)
  ShareholdingRecordDto shareholdingRecordToShareholdingRecordDto(ShareholdingRecord shareholdingRecord);

  @Mapping(target = "shareholdingEvent", ignore = true)
  ShareholdingRecord shareholdingRecordDtoToShareholdingRecord(ShareholdingRecordDto shareholdingRecordDto);

  @Mapping(target = "fundName",                         source = "fund.name")
  @Mapping(target = "fundShortName",                    source = "fund.shortName")
  @Mapping(target = "investorName",                     source = "investor.investorEntity.name")
  @Mapping(target = "investorVehicleName",              source = "investorVehicle.name")
  @Mapping(target = "closingType",                      source = "closingType.value")
  @Mapping(target = "commitment",                       source = "commitment")
  @Mapping(target = "commitmentPortion",                source = "commitmentPortion")
  @Mapping(target = "totalCommitment",                  source = "stats.totalCommitment")
  @Mapping(target = "totalCommitmentPortion",           source = "stats.totalCommitmentPortion")
  @Mapping(target = "totalCommitmentPortionWithinFund", source = "stats.totalCommitmentPortionWithinFund")
  @Mapping(target = "paidIn",                           source = "stats.paidIn")
  @Mapping(target = "distributed",                      source = "stats.distributed")
  @Mapping(target = "residualValue",                    source = "stats.residualValue")
  @Mapping(target = "residualValueDate",                source = "stats.residualValueDate")
  @Mapping(target = "dpi",                              source = "stats.dpi")
  @Mapping(target = "rvpi",                             source = "stats.rvpi")
  @Mapping(target = "tvpi",                             source = "stats.tvpi")
  @Mapping(target = "totalDrawn",                       source = "stats.totalDrawn")
  @Mapping(target = "totalRemaining",                   source = "stats.totalRemaining")
  FundShareholdingModelDTO fundShareholdingDtoToFundShareholdingModelDto(FundShareholdingDto dto);

  ShareholdingStatsModelDTO shareholdingStatsDtoToShareholdingStatsModelDTO(ShareholdingStatsDto stats) ;
}
