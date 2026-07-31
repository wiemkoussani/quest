package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.notice.Drawdown;
import com.africinvest.erp.domain.notice.DrawdownSubType;
import com.africinvest.erp.domain.notice.DrawdownSubTypeRecord;
import com.africinvest.erp.domain.notice.Notice;
import com.africinvest.erp.dto.notice.NoticeInvestorDto;
import com.africinvest.erp.dto.notice.NoticePDFInfoDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStats;
import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.notice.NoticeRepository;
import com.africinvest.erp.service.Investor.IInvestorNoticeService;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InvestorNoticeServiceImpl implements IInvestorNoticeService {


  public static final int RATE_SCALE_FACTOR = 100;

  private final InvestorMapper investorMapper;

  private final FundShareholdingRepository fundShareholdingRepository;

  private final NoticeRepository noticeRepository;

  private static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
    Set<Object> seen = ConcurrentHashMap.newKeySet();
    return t -> seen.add(keyExtractor.apply(t));
  }

  @Override
  public List<NoticeInvestorDto> getNoticeInvestorsByFundId(NoticePDFInfoDto infoDto, Long fundId) {
    HashMap<Investor, ShareholdingStats> shareholdingStats = new HashMap<>();
    List<NoticeInvestorDto> investors = new ArrayList<>();
    List<FundShareholding> fundShareholdings = fundShareholdingRepository.findByFundId(fundId);
    double totalCommitments = 0;
    if (infoDto.getNoticeId() != null) {
      Notice currentNotice = noticeRepository.findById(infoDto.getNoticeId()).orElse(null);
      fundShareholdings = fundShareholdings.stream()
          .filter(
              shareholding -> currentNotice.getContributors().contains(shareholding.getInvestor()))
          .collect(Collectors.toList());
    } else if (infoDto.isGlobal()) {
      List<Investor> allIncludedInvestors = noticeRepository.findAllNoticesInvestors();
      fundShareholdings = fundShareholdings.stream()
          .filter(shareholding -> allIncludedInvestors.contains(shareholding.getInvestor()))
          .collect(Collectors.toList());
    }
    totalCommitments = calculateTotalCommitmentsAndShareHoldingStatsMap(fundShareholdings, totalCommitments, shareholdingStats);
    List<Notice> notices = noticeRepository.findNoticeBeforeIssueDate(fundId,
        infoDto.getIssueDate());
    notices.stream().filter(e -> !Objects.equals(e.getId(), infoDto.getNoticeId())).forEach(notice ->
        notice.getDrawdownList().forEach(drawdown ->
            drawdown.getStats().stream()
                .filter(stat -> shareholdingStats.containsKey(stat.getInvestor()))
                .filter(distinctByKey(s -> s.getInvestor()))
                // stat.getSharesIssued() != null)
                .forEach(stat -> {
                  if (drawdown.getType().equals(NoticeSubTypeEnum.DRAWDOWN)) {
                    shareholdingStats.get(stat.getInvestor()).setCumulativeIssuedNbOfShares(
                        shareholdingStats.get(stat.getInvestor()).getCumulativeIssuedNbOfShares()
                            + stat.getSharesIssued());
                  } else {
                    shareholdingStats.get(stat.getInvestor()).setCumulativeRedeemedNbOfShares(
                        shareholdingStats.get(stat.getInvestor()).getCumulativeRedeemedNbOfShares()
                            + stat.getSharesIssued());
                  }
                })));
    // to be checked for usage on refactor
    for (Notice notice : notices) {
      if (!Objects.equals(notice.getId(), infoDto.getNoticeId())) {
        for (Drawdown drawdown : notice.getDrawdownList()) {
          if (drawdown.getType() != null && drawdown.getType().equals(NoticeSubTypeEnum.DRAWDOWN)) {
            for (DrawdownSubType subType : drawdown.getDrawdownSubTypeList()) {
              for (DrawdownSubTypeRecord record : subType.getRecords()) {
                if (shareholdingStats.containsKey(record.getInvestor()) && record.isChecked()) {
                  shareholdingStats.get(record.getInvestor())
                      .setTotalDrawn(shareholdingStats.get(record.getInvestor()).getTotalDrawn()
                          + record.getAmount());
                }
              }
            }
          }

        }
      }
    }
    for (Map.Entry<Investor, ShareholdingStats> entry : shareholdingStats.entrySet()) {
      ShareholdingStats stats = entry.getValue();
      stats.setTotalCommitmentPortion(
          NumericFormatter.formatRateFloat((stats.getTotalCommitment() / totalCommitments) * RATE_SCALE_FACTOR));
      stats.setTotalRemaining(stats.getTotalCommitment() - stats.getTotalDrawn());
      NoticeInvestorDto dto = new NoticeInvestorDto();
      dto.setInvestor(investorMapper.investorToInvestorDto(entry.getKey()));
      dto.setStats(stats);
      investors.add(dto);
    }
    return investors.stream().sorted((o1, o2) -> {
      if (o1.getStats().getTotalCommitment() == o2.getStats().getTotalCommitment()) {
        return o1.getInvestor().getInvestorEntity().getName().compareTo(o2.getInvestor().getName());
      } else if (o1.getStats().getTotalCommitment() < o2.getStats().getTotalCommitment()) {
        return 1;
      } else {
        return -1;
      }
    }).collect(Collectors.toList());
  }

  public double calculateTotalCommitmentsAndShareHoldingStatsMap(List<FundShareholding> fundShareholdings, double totalCommitments,
      HashMap<Investor, ShareholdingStats> shareholdingStats) {
    for (FundShareholding shareholding : fundShareholdings) {
      totalCommitments += shareholding.getCommitment();
      ShareholdingStats investorShareholdingStats = shareholdingStats.get(
          shareholding.getInvestor());
      if (investorShareholdingStats != null) {
        investorShareholdingStats.setTotalCommitment(
            investorShareholdingStats.getTotalCommitment() + shareholding.getCommitment());
      } else {
        investorShareholdingStats = new ShareholdingStats();
        investorShareholdingStats.setTotalCommitment(shareholding.getCommitment());
      }
      shareholdingStats.put(shareholding.getInvestor(), investorShareholdingStats);
    }
    return totalCommitments;
  }

  @Override
  public List<NoticeInvestorDto> getInvestorsByFundId(Long fundId) {
    HashMap<Investor, ShareholdingStats> shareholdingStats = new HashMap<>();
    List<NoticeInvestorDto> investors = new ArrayList<>();
    List<FundShareholding> fundShareholdings = fundShareholdingRepository.findByFundId(fundId);
    double totalCommitments = 0;
    totalCommitments = calculateTotalCommitmentsAndShareHoldingStatsMap(fundShareholdings, totalCommitments, shareholdingStats);
    for (Map.Entry<Investor, ShareholdingStats> entry : shareholdingStats.entrySet()) {
      ShareholdingStats stats = entry.getValue();
      stats.setTotalCommitmentPortion(
          NumericFormatter.formatRateFloat((stats.getTotalCommitment() / totalCommitments) * RATE_SCALE_FACTOR));
      stats.setTotalRemaining(stats.getTotalCommitment() - stats.getTotalDrawn());
      NoticeInvestorDto dto = new NoticeInvestorDto();
      dto.setInvestor(investorMapper.investorToInvestorDto(entry.getKey()));
      dto.setStats(stats);
      investors.add(dto);
    }
    return investors;

  }
}
