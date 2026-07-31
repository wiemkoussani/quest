package com.africinvest.erp.service.impl.notice;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.notice.DrawdownSubTypeRecord;
import com.africinvest.erp.domain.notice.Notice;
import com.africinvest.erp.dto.notice.*;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.notice.NoticeRepository;
import com.africinvest.erp.service.Investor.IInvestorNoticeService;
import com.africinvest.erp.service.notice.INoticesStatsService;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NoticesStatsServiceImpl implements INoticesStatsService {


  public static final int PERCENTAGE_MULTIPLIER = 100;
  public static final int ROUNDING_PRECISION = 4;
  private final NoticeRepository noticeRepository;
  private final FundRepository fundRepository;
  private final FundShareholdingRepository fundShareholdingRepository;
  private final IInvestorNoticeService investorNoticeService;

  private static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
    Set<Object> seen = ConcurrentHashMap.newKeySet();
    return t -> seen.add(keyExtractor.apply(t));
  }

  @Override
  @Transactional
  public DrawdownDto getCumulativeStats(NoticeStatsDto statsDto) {
    Map<Long, DrawdownDistributionStatsDto> statsByInvestorAsOfToday = this.getAsOfTodayCumulativeStatsByInvestor(
        statsDto);
    Map<Long, DrawdownDistributionStatsDto> statsByInvestor = new HashMap<>();
    DrawdownDto dto = statsDto.getDrawdowns().get(statsDto.getDrawdowns().size() - 1);
    statsDto.getDrawdowns().forEach(drawdownDto -> {
      drawdownDto.getDrawdownSubTypeList().forEach(subTypeDto -> {
        subTypeDto.getRecords().stream()
            .filter(distinctByKey(s -> Arrays.asList(s.getInvestor().getId())))
            .forEach(recordDto -> {
              updateInvestorToDrawdownDistributionStatsDtoMap(statsByInvestor, subTypeDto, recordDto);
            });
      });
    });
    statsByInvestor.entrySet().forEach(entry -> {
      entry.getValue().setCumulativeDistribution(
          entry.getValue().getCumulativeRecallableDistribution() + entry.getValue()
              .getCumulativeNonRecallableDistribution() + entry.getValue()
              .getCumulativeDividendsDistribution());
    });
    List<DrawdownDistributionStatsDto> resultStats = new ArrayList<>();
    dto.getStats().stream().filter(distinctByKey(s -> Arrays.asList(s.getInvestor().getId())))
        .forEach(stat -> {
          DrawdownDistributionStatsDto statDto = statsByInvestor.get(stat.getInvestor().getId());
          DrawdownDistributionStatsDto asOfTodayStatDto = statsByInvestorAsOfToday.get(
              stat.getInvestor().getId());
          statDto.setInvestor(stat.getInvestor());
          if (asOfTodayStatDto != null) {
            statDto.setCumulativeDrawdownContribution(statDto.getCumulativeDrawdownContribution()
                + asOfTodayStatDto.getCumulativeDrawdownContribution());
            statDto.setCumulativeDistribution(
                statDto.getCumulativeDistribution() + asOfTodayStatDto.getCumulativeDistribution());
            statDto.setCumulativeRecallableDistribution(
                statDto.getCumulativeRecallableDistribution()
                    + asOfTodayStatDto.getCumulativeRecallableDistribution());
            statDto.setCumulativeNonRecallableDistribution(
                statDto.getCumulativeNonRecallableDistribution()
                    + asOfTodayStatDto.getCumulativeNonRecallableDistribution());
            statDto.setCumulativeDividendsDistribution(statDto.getCumulativeDividendsDistribution()
                + asOfTodayStatDto.getCumulativeDividendsDistribution());
          }
          resultStats.add(statDto);
        });
    dto.setStats(resultStats);
    return dto;
  }

  @Override
  public NoticePDFAggregateStatDto getPdfAggregateStats(NoticePDFInfoDto infoDto) {
    NoticePDFAggregateStatDto aggregateStatsDto = new NoticePDFAggregateStatDto();
    List<FundShareholding> shareholdings = fundShareholdingRepository.findByFundIdAndInvestorIdBeforeClosingDate(
        infoDto.getFundId(), infoDto.getInvestorId());
    Double totalCommitmentAsOftoday = 0.0;
    for (FundShareholding fundShareholding : shareholdings) {
      totalCommitmentAsOftoday += fundShareholding.getCommitment();
    }
    aggregateStatsDto.setAggregateFundCommitmentsAsOfToday(totalCommitmentAsOftoday);
    Double TotalCommitmentByFund = fundShareholdingRepository.findTotalCommitmentByFundId(
        infoDto.getFundId());
    aggregateStatsDto.setCommitmentPercentage(NumericFormatter.formatRateFloat(
        aggregateStatsDto.getAggregateFundCommitmentsAsOfToday() * PERCENTAGE_MULTIPLIER / TotalCommitmentByFund));
    DrawdownDistributionStatsDto statDto = new DrawdownDistributionStatsDto();
    if (infoDto.getType().equals(NoticeSubTypeEnum.DRAWDOWN)) {
      List<Notice> notices = noticeRepository.findNoticeBeforeIssueDate(infoDto.getFundId(),
          infoDto.getIssueDate());
      notices.stream().filter(e -> !e.getId().equals(infoDto.getNoticeId())).forEach(notice -> {
        notice.getDrawdownList().forEach(drawdown -> {
          drawdown.getDrawdownSubTypeList().forEach(subType -> {
            subType.getRecords().stream()
                .filter(distinctByKey(s -> Arrays.asList(s.getInvestor().getId()))).filter(
                    e -> e.isChecked() && e.getInvestor().getId().equals(infoDto.getInvestorId()))
                .forEach(record -> {
                  statDto.setCumulativeDrawdownContribution(
                      statDto.getCumulativeDrawdownContribution() + (
                          (subType.getInvestorCashflowType() != null
                              && subType.getInvestorCashflowType().getType()
                              .equals(InvestorCashflowTypeEnum.CAPITAL_CALL)) ? record.getAmount()
                              : 0.0));
                  if (record.isRecallable() && subType.getInvestorCashflowType().getType()
                      .equals(InvestorCashflowTypeEnum.DISTRIBUTION)) {
                    statDto.setCumulativeRecallableDistribution(
                        statDto.getCumulativeRecallableDistribution() + record.getAmount());
                  }
                });
          });
        });
      });
      aggregateStatsDto.setAggregateUndrawnCommitmentsAsOfToday(
          aggregateStatsDto.getAggregateFundCommitmentsAsOfToday()
              - statDto.getCumulativeDrawdownContribution()
              - statDto.getCumulativeRecallableDistribution());
      Notice notice = noticeRepository.findById(infoDto.getNoticeId()).orElse(null);
      Double aggregateFundCommitment = 0.0;
      Double cumulativeRecallableDistribution = 0.0;
      aggregateFundCommitment = notice.getDrawdownList().stream()
          .flatMap(drawdown -> drawdown.getDrawdownSubTypeList().stream()).filter(
              subType -> (subType.getInvestorCashflowType() != null
                  && subType.getInvestorCashflowType().getType()
                  .equals(InvestorCashflowTypeEnum.CAPITAL_CALL)))
          .flatMap(subType -> subType.getRecords().stream())
          .filter(distinctByKey(s -> Arrays.asList(s.getInvestor().getId()))).filter(
              record -> record.isChecked() && record.getInvestor().getId()
                  .equals(infoDto.getInvestorId())).mapToDouble(e -> e.getAmount())
          .reduce(0, Double::sum);
      cumulativeRecallableDistribution = notice.getDrawdownList().stream()
          .flatMap(drawdown -> drawdown.getDrawdownSubTypeList().stream()).filter(
              subType -> (subType.getInvestorCashflowType() != null
                  && subType.getInvestorCashflowType().getType()
                  .equals(InvestorCashflowTypeEnum.DISTRIBUTION)))
          .flatMap(subType -> subType.getRecords().stream())
          .filter(distinctByKey(s -> Arrays.asList(s.getInvestor().getId()))).filter(
              record -> record.isChecked() && record.getInvestor().getId()
                  .equals(infoDto.getInvestorId()) && record.isRecallable())
          .mapToDouble(e -> e.getAmount()).reduce(0, Double::sum);
      aggregateStatsDto.setAggregateUndrawnCommitmentsFollowingNotice(
          aggregateStatsDto.getAggregateUndrawnCommitmentsAsOfToday() - aggregateFundCommitment
              - cumulativeRecallableDistribution);

    }
    return aggregateStatsDto;
  }

  @Override
  public DrawdownDto getShareholdingStats(NoticeStatsDto noticeStatsDto) {
    Map<Long, Double> cumulativeIssuedNbOfSharesByInvestor = new HashMap<>();
    Map<Long, Double> cumulativeRedeemedNbOfSharesByInvestor = new HashMap<>();
    Map<Long, Double> totalAmountByInvestor;
    Double totalShares = 0.0;
    DrawdownDto dto = noticeStatsDto.getDrawdowns().get(noticeStatsDto.getDrawdowns().size() - 1);
    if (!noticeStatsDto.isFromInput()) {
      Fund fund = fundRepository.findById(noticeStatsDto.getFundId()).orElse(null);
      totalAmountByInvestor = getTotalAmountByInvestorMap(dto);
      Double shareValuePerUnit =
          (fund.getShareValuePerUnit() != null) ? fund.getShareValuePerUnit() : 0.0;
      for (DrawdownDistributionStatsDto statDto : dto.getStats()) {
        Double sharesIssued = (shareValuePerUnit.compareTo(0.0) != 0) ? (
            totalAmountByInvestor.get(statDto.getInvestor().getId()) / shareValuePerUnit) : 0.0;
        statDto.setSharesIssued(NumericFormatter.roundAsDouble(sharesIssued, ROUNDING_PRECISION));
      }
      noticeStatsDto.getDrawdowns().set(noticeStatsDto.getDrawdowns().size() - 1, dto);
    }
    if (noticeStatsDto.getInvestors() == null) {
      NoticePDFInfoDto infoDto = new NoticePDFInfoDto(noticeStatsDto.getNoticeId(),
          noticeStatsDto.getIssueDate(), false);
      noticeStatsDto.setInvestors(
          investorNoticeService.getNoticeInvestorsByFundId(infoDto, noticeStatsDto.getFundId()));
    }
    for (DrawdownDto drawdownDto : noticeStatsDto.getDrawdowns()) {
      List<DrawdownDistributionStatsDto> investorsStats = drawdownDto.getStats();
      for (DrawdownDistributionStatsDto statsDto : investorsStats) {
        NoticeInvestorDto investorDto = noticeStatsDto.getInvestors().stream()
            .filter(inv -> inv.getInvestor().getId().equals(statsDto.getInvestor().getId()))
            .findFirst().orElse(null);
        if (investorDto != null) {
          if (!cumulativeIssuedNbOfSharesByInvestor.containsKey(statsDto.getInvestor().getId())) {
            cumulativeIssuedNbOfSharesByInvestor.put(statsDto.getInvestor().getId(),
                investorDto.getStats().getCumulativeIssuedNbOfShares());
          }
          if (!cumulativeRedeemedNbOfSharesByInvestor.containsKey(statsDto.getInvestor().getId())) {
            cumulativeRedeemedNbOfSharesByInvestor.put(statsDto.getInvestor().getId(),
                investorDto.getStats().getCumulativeRedeemedNbOfShares());
          }
          if (drawdownDto.getType().equals(NoticeSubTypeEnum.DRAWDOWN)) {
            Double sum = cumulativeIssuedNbOfSharesByInvestor.get(statsDto.getInvestor().getId())
                + statsDto.getSharesIssued();
            cumulativeIssuedNbOfSharesByInvestor.put(statsDto.getInvestor().getId(), sum);
          } else {
            Double sum = cumulativeRedeemedNbOfSharesByInvestor.get(statsDto.getInvestor().getId())
                + statsDto.getSharesIssued();
            cumulativeRedeemedNbOfSharesByInvestor.put(statsDto.getInvestor().getId(), sum);
          }
        }
      }
    }
    Double totalIssuedShares = cumulativeIssuedNbOfSharesByInvestor.values().stream()
        .reduce(0.0, Double::sum);
    Double totalRedeemedShares = cumulativeRedeemedNbOfSharesByInvestor.values().stream()
        .reduce(0.0, Double::sum);
    totalShares =
        (Double.compare(Math.abs(totalIssuedShares), Math.abs(totalRedeemedShares)) < 0) ? 0
            : totalIssuedShares + totalRedeemedShares;
    for (DrawdownDistributionStatsDto statsDto : dto.getStats()) {
      totalIssuedShares = cumulativeIssuedNbOfSharesByInvestor.getOrDefault(
          statsDto.getInvestor().getId(), 0.0);
      totalRedeemedShares = cumulativeRedeemedNbOfSharesByInvestor.getOrDefault(
          statsDto.getInvestor().getId(), 0.0);
      statsDto.setCumulativeIssuedNbOfShares(totalIssuedShares);
      statsDto.setCumulativeRedeemedNbOfShares(totalRedeemedShares);
      statsDto.setNumberOfShares(
          (Double.compare(Math.abs(totalIssuedShares), Math.abs(totalRedeemedShares)) < 0) ? 0
              : Double.valueOf(totalIssuedShares + totalRedeemedShares));
      statsDto.setPercentageShareholding((Double.compare(totalShares, 0.0) == 0) ? 0.0
          : NumericFormatter.formatRateFloat(
              ((Double.compare(Math.abs(totalIssuedShares), Math.abs(totalRedeemedShares)) < 0)
                  ? 0.0 : statsDto.getNumberOfShares()) * PERCENTAGE_MULTIPLIER / totalShares));
    }
    return dto;
  }

  public Map<Long, Double> getTotalAmountByInvestorMap(DrawdownDto dto) {
    Map<Long, Double> totalAmountByInvestorMap = new HashMap<>();
    for (DrawdownSubTypeDto subTypeDto : dto.getDrawdownSubTypeList()) {
      for (DrawdownSubTypeRecordDto recordDto : subTypeDto.getRecords()) {
        if (!totalAmountByInvestorMap.containsKey(recordDto.getInvestor().getId())) {
          totalAmountByInvestorMap.put(recordDto.getInvestor().getId(),
              (subTypeDto.getInvestorCashflowType() != null
                  && !subTypeDto.getInvestorCashflowType().getType()
                  .equals(InvestorCashflowTypeEnum.DISTRIBUTION_OF_CURRENT_PROCEEDS))
                  ? recordDto.getAmount() : 0.0);
        } else {
          Double sum = totalAmountByInvestorMap.get(recordDto.getInvestor().getId()) + (
              (subTypeDto.getInvestorCashflowType() != null
                  && subTypeDto.getInvestorCashflowType().getCategory() != null
                  && !subTypeDto.getInvestorCashflowType().getType()
                  .equals(InvestorCashflowTypeEnum.DISTRIBUTION_OF_CURRENT_PROCEEDS))
                  ? recordDto.getAmount() : 0.0);
          totalAmountByInvestorMap.put(recordDto.getInvestor().getId(), sum);
        }
      }
    }
    return totalAmountByInvestorMap;
  }

  @Override
  @Transactional
  public DrawdownDto getStats(NoticeStatsDto statsDto) {
    Map<Long, DrawdownDistributionStatsDto> statsByInvestorAsOfToday = this.getAsOfTodayCumulativeStatsByInvestor(
        statsDto);
    Map<Long, DrawdownDistributionStatsDto> statsByInvestor = new HashMap<>();
    DrawdownDto dto = statsDto.getDrawdowns().get(statsDto.getDrawdowns().size() - 1);

    for (DrawdownDto drawdownDto : statsDto.getDrawdowns()) {
      for (DrawdownSubTypeDto subTypeDto : drawdownDto.getDrawdownSubTypeList()) {
        for (DrawdownSubTypeRecordDto recordDto : subTypeDto.getRecords()) {
          updateInvestorToDrawdownDistributionStatsDtoMap(statsByInvestor, subTypeDto, recordDto);
        }
      }
    }
    statsByInvestor.forEach((key, value) -> value.setCumulativeDistribution(
        value.getCumulativeRecallableDistribution() + value
            .getCumulativeNonRecallableDistribution() + value
            .getCumulativeDividendsDistribution()));

    List<DrawdownDistributionStatsDto> resultStats = new ArrayList<>();
    dto.getStats().stream()
        .filter(distinctByKey(s -> Arrays.asList(s.getInvestor().getId()))).forEach(statDto -> {
          DrawdownDistributionStatsDto stats = statsByInvestor.get(statDto.getInvestor().getId());
          DrawdownDistributionStatsDto asOfTodayStats = statsByInvestorAsOfToday.get(
              statDto.getInvestor().getId());
          stats.setInvestor(statDto.getInvestor());
          NoticeInvestorDto noticeInvestorDto = new NoticeInvestorDto();
          for (NoticeInvestorDto noticeInvDto : statsDto.getInvestors()) {
            if (noticeInvDto.getInvestor().getId().equals(statDto.getInvestor().getId())) {
              noticeInvestorDto = noticeInvDto;
              break;
            }
          }
          Double totalCumulativeContribution =
              statsByInvestor.get(statDto.getInvestor().getId()).getCumulativeDrawdownContribution() + (
                  (asOfTodayStats != null) ? asOfTodayStats.getCumulativeDrawdownContribution() : 0.0);
          Double totalCumulativeDistribution =
              statsByInvestor.get(statDto.getInvestor().getId()).getCumulativeDistribution() + (
                  (asOfTodayStats != null) ? asOfTodayStats.getCumulativeDistribution() : 0.0);
          Double totalRecallable =
              statsByInvestor.get(statDto.getInvestor().getId()).getCumulativeRecallableDistribution()
                  + ((asOfTodayStats != null) ? asOfTodayStats.getCumulativeRecallableDistribution()
                  : 0.0);
          stats.setUnfundedCommitment(
              noticeInvestorDto.getStats().getTotalCommitment() - totalCumulativeContribution
                  - totalRecallable);
          stats.setNetCapitalContribution(totalCumulativeContribution + totalCumulativeDistribution);
          resultStats.add(stats);
        });
    dto.setStats(resultStats);
    return dto;
  }

  public void updateInvestorToDrawdownDistributionStatsDtoMap(Map<Long, DrawdownDistributionStatsDto> statsByInvestor,
      DrawdownSubTypeDto subTypeDto, DrawdownSubTypeRecordDto recordDto) {
    if (!statsByInvestor.containsKey(recordDto.getInvestor().getId())) {
      statsByInvestor.put(recordDto.getInvestor().getId(),
          new DrawdownDistributionStatsDto());
    }
    statsByInvestor.get(recordDto.getInvestor().getId()).setCumulativeDrawdownContribution(
        statsByInvestor.get(recordDto.getInvestor().getId())
            .getCumulativeDrawdownContribution() + (
            (subTypeDto.getInvestorCashflowType() != null
                && subTypeDto.getInvestorCashflowType().getType()
                .equals(InvestorCashflowTypeEnum.CAPITAL_CALL)) ? recordDto.getAmount()
                : 0.0));
    if (recordDto.isRecallable() && subTypeDto.getInvestorCashflowType().getType()
        .equals(InvestorCashflowTypeEnum.DISTRIBUTION)) {
      statsByInvestor.get(recordDto.getInvestor().getId())
          .setCumulativeRecallableDistribution(
              statsByInvestor.get(recordDto.getInvestor().getId())
                  .getCumulativeRecallableDistribution() + recordDto.getAmount());
    }
    if (!recordDto.isRecallable() && subTypeDto.getInvestorCashflowType().getType()
        .equals(InvestorCashflowTypeEnum.DISTRIBUTION)) {
      statsByInvestor.get(recordDto.getInvestor().getId())
          .setCumulativeNonRecallableDistribution(
              statsByInvestor.get(recordDto.getInvestor().getId())
                  .getCumulativeNonRecallableDistribution() + recordDto.getAmount());
    }
    statsByInvestor.get(recordDto.getInvestor().getId()).setCumulativeDividendsDistribution(
        statsByInvestor.get(recordDto.getInvestor().getId())
            .getCumulativeDividendsDistribution() + (
            (subTypeDto.getInvestorCashflowType() != null
                && subTypeDto.getInvestorCashflowType().getType()
                .equals(InvestorCashflowTypeEnum.DISTRIBUTION_OF_CURRENT_PROCEEDS))
                ? recordDto.getAmount() : 0.0));
  }

  @Transactional
  public Map<Long, DrawdownDistributionStatsDto> getAsOfTodayCumulativeStatsByInvestor(
      NoticeStatsDto statsDto) {
    List<Notice> notices = noticeRepository.findNoticeBeforeIssueDate(statsDto.getFundId(),
        statsDto.getIssueDate());
    Map<Long, DrawdownDistributionStatsDto> asOfTodayStatsByInvestor = new HashMap<>();
    notices.stream().filter(e -> !e.getId().equals(statsDto.getNoticeId())).forEach(notice -> {
      notice.getDrawdownList().forEach(drawdown -> {
        drawdown.getDrawdownSubTypeList().forEach(subType -> {
          subType.getRecords().stream()
              .filter(distinctByKey(s -> Arrays.asList(s.getInvestor().getId())))
              .filter(DrawdownSubTypeRecord::isChecked).forEach(record -> {
                if (!asOfTodayStatsByInvestor.containsKey(record.getInvestor().getId())) {
                  asOfTodayStatsByInvestor.put(record.getInvestor().getId(),
                      new DrawdownDistributionStatsDto());
                }
                asOfTodayStatsByInvestor.get(record.getInvestor().getId())
                    .setCumulativeDrawdownContribution(
                        asOfTodayStatsByInvestor.get(record.getInvestor().getId())
                            .getCumulativeDrawdownContribution() + (
                            (record.getDrawdownSubType().getInvestorCashflowType() != null
                                && record.getDrawdownSubType().getInvestorCashflowType().getType()
                                .equals(InvestorCashflowTypeEnum.CAPITAL_CALL)) ? record.getAmount()
                                : 0.0));
                if (record.isRecallable() && record.getDrawdownSubType().getInvestorCashflowType()
                    .getType().equals(InvestorCashflowTypeEnum.DISTRIBUTION)) {
                  asOfTodayStatsByInvestor.get(record.getInvestor().getId())
                      .setCumulativeRecallableDistribution(
                          asOfTodayStatsByInvestor.get(record.getInvestor().getId())
                              .getCumulativeRecallableDistribution() + record.getAmount());
                }
                if (!record.isRecallable() && record.getDrawdownSubType().getInvestorCashflowType()
                    .getType().equals(InvestorCashflowTypeEnum.DISTRIBUTION)) {
                  asOfTodayStatsByInvestor.get(record.getInvestor().getId())
                      .setCumulativeNonRecallableDistribution(
                          asOfTodayStatsByInvestor.get(record.getInvestor().getId())
                              .getCumulativeNonRecallableDistribution() + record.getAmount());
                }
                asOfTodayStatsByInvestor.get(record.getInvestor().getId())
                    .setCumulativeDividendsDistribution(
                        asOfTodayStatsByInvestor.get(record.getInvestor().getId())
                            .getCumulativeDividendsDistribution() + (
                            (record.getDrawdownSubType().getInvestorCashflowType() != null
                                && record.getDrawdownSubType().getInvestorCashflowType().getType()
                                .equals(InvestorCashflowTypeEnum.DISTRIBUTION_OF_CURRENT_PROCEEDS))
                                ? record.getAmount() : 0.0));
              });

        });
      });
    });
    asOfTodayStatsByInvestor.forEach((key, value) -> value.setCumulativeDistribution(
        value.getCumulativeRecallableDistribution() + value
            .getCumulativeNonRecallableDistribution() + value
            .getCumulativeDividendsDistribution()));
    return asOfTodayStatsByInvestor;
  }
}
