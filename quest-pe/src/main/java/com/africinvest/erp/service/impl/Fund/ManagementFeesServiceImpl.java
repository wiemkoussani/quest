package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.converters.mappers.ManagementFeesMapper;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.fund.ManagementFeesConfigurationPerYear;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.ManagementFeesConfigurationDto;
import com.africinvest.erp.dto.fund.ManagementFeesDto;
import com.africinvest.erp.dto.fund.ManagementFeesStatsByYearDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStats;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.fund.ManagementFeesConfigurationPerYearRepository;
import com.africinvest.erp.service.Fund.IManagementFeesService;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ManagementFeesServiceImpl implements IManagementFeesService {

  public static final int PERCENTAGE_SCALE_FACTOR = 100;
  private final FundShareholdingRepository fundShareholdingRepo;

  private final InvestorMapper investorMapper;

  private final ManagementFeesMapper managementFeesMapper;

  private final ManagementFeesConfigurationPerYearRepository managementFeesConfigurationPerYearRepository;

  @Override
  public ResultListWrapper<ManagementFeesDto> getShareholdingByFundId(Long fundId,
      List<Integer> filteredyears,
      int page, int itemPerPage) {
    HashMap<Investor, ShareholdingStats> shareholdingStatsByInvestor = new HashMap<>();
    List<ManagementFeesDto> feesDto = new ArrayList<>();
    List<FundShareholding> fundShareholdings = fundShareholdingRepo.findByFundIdOrderByCommitmentDesc(
        fundId,
        PageRequest.of(page - 1, itemPerPage));
    AtomicReference<Double> totalCommitments = new AtomicReference<>(0.0);
    fundShareholdings.stream()
        .peek(sh -> totalCommitments.set(totalCommitments.get() + sh.getCommitment()))
        .filter(shareholding -> shareholding.getClosingDate().getTime() <= new Date().getTime())
        .forEach(shareholding -> {
          ShareholdingStats stats =
              (shareholdingStatsByInvestor.get(shareholding.getInvestor()) != null)
                  ? shareholdingStatsByInvestor.get(shareholding.getInvestor())
                  : new ShareholdingStats();
          stats.setTotalCommitment(
              (shareholdingStatsByInvestor.get(shareholding.getInvestor()) != null)
                  ? stats.getTotalCommitment() + shareholding.getCommitment()
                  : shareholding.getCommitment());
          shareholdingStatsByInvestor.put(shareholding.getInvestor(), stats);
        });

    for (HashMap.Entry<Investor, ShareholdingStats> entry : shareholdingStatsByInvestor.entrySet()) {
      ManagementFeesDto dto = new ManagementFeesDto();
      dto.setInvestor(investorMapper.investorToInvestorDto(entry.getKey()));
      dto.setTotalCommitment(entry.getValue().getTotalCommitment());
      dto.setCommitmentPercentage((totalCommitments.get() > 0) ? NumericFormatter
          .formatRateFloat((entry.getValue().getTotalCommitment() / totalCommitments.get()) * PERCENTAGE_SCALE_FACTOR)
          : 0);
      feesDto.add(dto);
    }
    Long count = fundShareholdingRepo.countShareholdersByFund(fundId);

    List<ManagementFeesConfigurationPerYear> configs = (filteredyears.isEmpty())
        ? managementFeesConfigurationPerYearRepository.findByFundId(fundId)
        : managementFeesConfigurationPerYearRepository.findByFundIdAndYearIN(fundId, filteredyears);
    for (ManagementFeesConfigurationPerYear config : configs) {
      for (ManagementFeesDto dto : feesDto) {
        dto.getStatsByYear()
            .add(this.calculateStatsFromConfiguration(dto, config, shareholdingStatsByInvestor));
      }
    }

    return new ResultListWrapper<>(count, feesDto);
  }

  private ManagementFeesStatsByYearDto calculateStatsFromConfiguration(ManagementFeesDto dto,
      ManagementFeesConfigurationPerYear config,
      HashMap<Investor, ShareholdingStats> shareholdingStatsByInvestor) {
    ManagementFeesStatsByYearDto statPerYearDto = new ManagementFeesStatsByYearDto();
    statPerYearDto.setYear(config.getYear());
    List<Long> includedInvestorIds = config.getIncludedInvestors().stream()
        .mapToLong(Investor::getId).boxed()
        .collect(Collectors.toList());
    List<Long> excludedInvestorIds = config.getExcludedInvestors().stream()
        .mapToLong(Investor::getId).boxed()
        .collect(Collectors.toList());
    if (includedInvestorIds.contains(dto.getInvestor().getId())) {
      Double includedInvestmentSum = shareholdingStatsByInvestor.entrySet().stream()
          .filter(e -> includedInvestorIds.contains(e.getKey().getId()))
          .mapToDouble(e -> e.getValue().getTotalCommitment()).reduce(0, Double::sum);
      Double excludedInvestmentSum = shareholdingStatsByInvestor.entrySet().stream()
          .filter(e -> excludedInvestorIds.contains(e.getKey().getId()))
          .mapToDouble(e -> e.getValue().getTotalCommitment()).reduce(0, Double::sum);
      Double subjectToManagementFees = includedInvestmentSum - excludedInvestmentSum;
      statPerYearDto.setManagementFeesPercentage((subjectToManagementFees > 0)
          ? NumericFormatter.formatRateFloat(
          (dto.getTotalCommitment() / subjectToManagementFees) * PERCENTAGE_SCALE_FACTOR)
          : 0);
      long investmentPeriodInMillies = Math
          .abs(config.getEndOfInvestmentDate().getTime() - config.getBeginOfInvestmentDate()
              .getTime());
      long investmentPeriod =
          TimeUnit.DAYS.convert(investmentPeriodInMillies, TimeUnit.MILLISECONDS) + 1;
      statPerYearDto.setFirstSemesterAmount(
          (dto.getTotalCommitment() * config.getAnnualFees() * investmentPeriod) / 36500);

      long divestmentAndinvestmentDiffInMillies = Math
          .abs(config.getBeginOfDivestmentDate().getTime() - config.getEndOfInvestmentDate()
              .getTime());
      long divestmentAndinvestmentDiff = TimeUnit.DAYS.convert(divestmentAndinvestmentDiffInMillies,
          TimeUnit.MILLISECONDS) + 1;
      long divestmentPeriodInMillies = Math
          .abs(config.getEndOfDivestmentDate().getTime() - config.getBeginOfDivestmentDate()
              .getTime());
      long divestmentPeriod =
          TimeUnit.DAYS.convert(divestmentPeriodInMillies, TimeUnit.MILLISECONDS) + 1;
      statPerYearDto.setSecondSemesterAmount(
          ((dto.getTotalCommitment() * config.getAnnualFees() * divestmentAndinvestmentDiff)
              / 36500)
              + (config.getCostOfInvestment() * statPerYearDto.getManagementFeesPercentage()
              * config.getAnnualFees() * divestmentPeriod) / 3650000);
    }
    return statPerYearDto;
  }


  @Override
  public ResultListWrapper<ManagementFeesDto> calculateStatsPerYear(Long fundId,
      ManagementFeesConfigurationDto configDto) {
    HashMap<Investor, ShareholdingStats> shareholdingStatsByInvestor = new HashMap<>();
    List<ManagementFeesDto> feesDto = new ArrayList<>();
    List<FundShareholding> fundShareholdings = fundShareholdingRepo.findByFundId(fundId);
    AtomicReference<Double> totalCommitments = new AtomicReference<>(0.0);
    fundShareholdings.stream()
        .peek(sh -> totalCommitments.set(totalCommitments.get() + sh.getCommitment()))
        .filter(shareholding -> shareholding.getClosingDate().getTime() <= new Date().getTime())
        .forEach(shareholding -> {
          ShareholdingStats stats =
              (shareholdingStatsByInvestor.get(shareholding.getInvestor()) != null)
                  ? shareholdingStatsByInvestor.get(shareholding.getInvestor())
                  : new ShareholdingStats();
          stats.setTotalCommitment(
              (shareholdingStatsByInvestor.get(shareholding.getInvestor()) != null)
                  ? stats.getTotalCommitment() + shareholding.getCommitment()
                  : shareholding.getCommitment());
          shareholdingStatsByInvestor.put(shareholding.getInvestor(), stats);
        });

    for (HashMap.Entry<Investor, ShareholdingStats> entry : shareholdingStatsByInvestor.entrySet()) {
      ManagementFeesDto dto = new ManagementFeesDto();
      dto.setInvestor(investorMapper.investorToInvestorDto(entry.getKey()));
      dto.setTotalCommitment(entry.getValue().getTotalCommitment());
      dto.setCommitmentPercentage((totalCommitments.get() > 0) ? NumericFormatter
          .formatRateFloat((entry.getValue().getTotalCommitment() / totalCommitments.get()) * PERCENTAGE_SCALE_FACTOR)
          : 0);
      feesDto.add(dto);
    }
    Long count = fundShareholdingRepo.countShareholdersByFund(fundId);
    ManagementFeesConfigurationPerYear config = managementFeesMapper
        .managementFeesConfigurationDtoToManagementFeesConfigurationPerYear(configDto);
    feesDto.stream().forEach(fee -> fee.getStatsByYear()
        .add(this.calculateStatsFromConfiguration(fee, config, shareholdingStatsByInvestor)));
    return new ResultListWrapper<>(count, feesDto);
  }

}
