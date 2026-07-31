package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.domain.notice.*;
import com.africinvest.erp.dto.notice.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.*;
import java.util.stream.Collectors;

@Mapper(config = GlobalMapperConfig.class, uses = {
    FundMapper.class,
    InvestorMapper.class,
    CommentMapper.class,
    InvestorCashflowTypeMapper.class,
    LocationMapper.class,
    CompanyMapper.class,
    ReportNoticeContactMapper.class
})
public interface NoticeMapper {

  @Mapping(target = "drawdownList", ignore = true)
  @Mapping(target = "contributors", ignore = true)
  Notice noticeDtoToNotice(NoticeDto noticeDto);

  NoticeDto noticeToNoticeDto(Notice notice);

  NoticeShortcutDto noticeToNoticeShortcutDto(Notice notice);

  @Mapping(target = "notice", ignore = true)
  @Mapping(target = "stats", ignore = true)
  @Mapping(target = "statsByInvestor", source = "stats", qualifiedByName = "setDrawdownDtoStatsByInvestor")
  DrawdownShortcutDto drawdownToDrawdownShortcutDto(Drawdown drawdown);

  @Named(value = "drawdownDistributionStatsToGlobalDrawdownDistributionStatsDto")
  @Mapping(target = "drawdown", ignore = true)
  DrawdownDistributionStatsDto drawdownDistributionStatsToGlobalDrawdownDistributionStatsDto(DrawdownDistributionStats drawdownDistributionStats);

  @Mapping(target = "notice", ignore = true)
  @Mapping(target = "drawdownSubTypeList", source = "drawdownSubTypeList", qualifiedByName = "setDrawdownDtoSubTypeList")
  @Mapping(target = "statsByInvestor", source = "stats", qualifiedByName = "setDrawdownDtoStatsByInvestor")
  DrawdownDto drawdownToDrawdownDto(Drawdown drawdown);

  @Named("setDrawdownDtoSubTypeList")
  default List<DrawdownSubTypeDto> setDrawdownDtoSubTypeList(Set<DrawdownSubType> drawdownSubTypeList) {
    List<DrawdownSubTypeDto> drawdownSubTypeDtoList = new ArrayList<>();
    if (drawdownSubTypeList != null) {
      drawdownSubTypeDtoList = drawdownSubTypeList.stream()
          .sorted(Comparator.comparingInt(DrawdownSubType::getOrderInDrawdown))
          .map(this::drawdownSubTypeToDrawdownSubTypeDto).collect(Collectors.toList());
    }
    return drawdownSubTypeDtoList;
  }

  @Named("setDrawdownDtoStatsByInvestor")
  default Map<String, DrawdownDistributionStatsDto> setDrawdownDtoStatsByInvestor(Set<DrawdownDistributionStats> stats) {
    Map<String, DrawdownDistributionStatsDto> statsByInvestor = new HashMap<>();
    if (stats != null) {
      for (DrawdownDistributionStats stat : stats) {
        statsByInvestor.put(stat.getInvestor().getId().toString(), drawdownDistributionStatsToDrawdownDistributionStatsDto(stat));
      }
    }
    return statsByInvestor;
  }

  @Mapping(target = "notice", ignore = true)
  @Mapping(target = "drawdownSubTypeList", ignore = true)
  Drawdown drawdownDtoToDrawdown(DrawdownDto drawdownDto);

  @Mapping(target = "fundCashflow", source = "cashflowId", qualifiedByName = "setDrawdownSubTypeRecordFundCashflow")
  DrawdownSubTypeRecord drawdownSubTypeRecordDtoToDrawdownSubTypeRecord(DrawdownSubTypeRecordDto drawdownSubTypeRecordDto);

  @Named("setDrawdownSubTypeRecordFundCashflow")
  default CapitalCallAndDist setDrawdownSubTypeRecordFundCashflow(Long cashflowId) {
    if (cashflowId != null) {
      CapitalCallAndDist cc = new CapitalCallAndDist();
      cc.setId(cashflowId);
      return cc;
    } else {
      return null;
    }
  }

  @Mapping(target = "drawdownSubType", ignore = true)
  @Mapping(target = "cashflowId", source = "fundCashflow.id")
  DrawdownSubTypeRecordDto drawdownSubTypeRecordToDrawdownSubTypeRecordDto(DrawdownSubTypeRecord drawdownSubTypeRecord);

  @Mapping(target = "date", ignore = true)
  @Mapping(target = "drawdown", ignore = true)
  @Mapping(target = "order", source = "orderInDrawdown")
  @Mapping(target = "recordByInvestor", source = "records", qualifiedByName = "setDrawdownSubTypeDtoRecordByInvestor")
  DrawdownSubTypeDto drawdownSubTypeToDrawdownSubTypeDto(DrawdownSubType drawdownSubType);

  @Named("setDrawdownSubTypeDtoRecordByInvestor")
  default Map<String, DrawdownSubTypeRecordDto> setDrawdownSubTypeDtoRecordByInvestor(Set<DrawdownSubTypeRecord> records) {
    Map<String, DrawdownSubTypeRecordDto> recordByInvestor = new HashMap<>();
    if (records != null) {
      for (DrawdownSubTypeRecord subTypeRecord : records) {
        recordByInvestor.put(subTypeRecord.getInvestor().getId().toString(), drawdownSubTypeRecordToDrawdownSubTypeRecordDto(subTypeRecord));
      }
    }
    return recordByInvestor;
  }

  @Mapping(target = "orderInDrawdown", source = "order")
  @Mapping(target = "date", ignore = true)
  @Mapping(target = "records", ignore = true)
  DrawdownSubType drawdownSubTypeDtoToDrawdownSubType(DrawdownSubTypeDto drawdownSubTypeDto);

  @Mapping(target = "drawdown", ignore = true)
  DrawdownDistributionShareholdingStatsDto drawdownDistributionShareholdingStatsToDrawdownDistributionShareholdingStatsDto(DrawdownDistributionShareholdingStats drawdownDistributionShareholdingStats);

  @Mapping(target = "drawdown", ignore = true)
  DrawdownDistributionShareholdingStats drawdownDistributionShareholdingStatsDtoToDrawdownDistributionShareholdingStats(DrawdownDistributionShareholdingStatsDto drawdownDistributionShareholdingStatsDto);

  @Mapping(target = "drawdown", ignore = true)
  DrawdownDistributionCumulativeDto drawdownDistributionCumulativeDrawdownDistributionCumulativeDto(DrawdownDistributionCumulative drawdownDistributionCumulative);

  @Mapping(target = "drawdown", ignore = true)
  DrawdownDistributionCumulative drawdownDistributionCumulativeDtoToDrawdownDistributionCumulative(DrawdownDistributionCumulativeDto drawdownDistributionCumulativeDto);

  @Mapping(target = "drawdown", ignore = true)
  DrawdownDistributionStatsDto drawdownDistributionStatsToDrawdownDistributionStatsDto(DrawdownDistributionStats drawdownDistributionStats);

  @Mapping(target = "drawdown", ignore = true)
  DrawdownDistributionStats drawdownDistributionStatsDtoToDrawdownDistributionStats(DrawdownDistributionStatsDto drawdownDistributionStatsDto);

  NoticeReportConfiguration noticeReportConfigurationDtoToNoticeReportConfiguration(NoticeReportConfigurationDto noticeReportConfigurationDto);

  NoticeReportConfigurationDto noticeReportConfigurationToNoticeReportConfigurationDto(NoticeReportConfiguration noticeReportConfiguration);

  default PartialCashflow drawdownSubTypeRecordToPartialCashflow(DrawdownSubTypeRecord drawdownSubTypeRecord) {
    return new PartialCashflow(drawdownSubTypeRecord.getDrawdownSubType().getDrawdown().getDate(), drawdownSubTypeRecord.getAmount() * -1);
  }
}
