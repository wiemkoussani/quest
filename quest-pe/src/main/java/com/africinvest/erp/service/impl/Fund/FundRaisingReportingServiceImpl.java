package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.dto.commons.CommitmentChildReportingDto;
import com.africinvest.erp.dto.commons.CommitmetReportingDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingPerFundMetricsDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingPerInvestorMetricsDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingPerInvestorStatusMetricsDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingPerStatusMetricsDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingReportingFilterDto;
import com.africinvest.erp.dto.investor.InvestorFundsOwnership;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionPerStatusDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.service.Fund.IFundRaisingReportingService;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundRaisingReportingServiceImpl implements IFundRaisingReportingService {

  private final FundRaisingRepository fundRaisingRepository;
  private final FundShareholdingRepository fundShareholdingRepository;
  private final IForexService forexService;
  private final IParameterTypesService parameterTypesService;


  @Override
  @Transactional
  public List<FundRaisingPerFundMetricsDto> getFilteredFundsMetrics(FundRaisingReportingFilterDto filter) {
    List<FundRaising> fundRaisings = getFilteredFundRaisings(filter);
    List<FundRaisingPerFundMetricsDto> statsPerFund = new ArrayList<>();
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    Fund fund;
    double euroRateCoeff;
    Double amountInEur;
    Double totalAmountInEur = 0d;
    Currency currency;
    for (FundRaising fundRaising : fundRaisings) {
      fund = fundRaising.getFundName();
      currency = fund.getCurrency();
      euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
      amountInEur = fundRaising.getAmount() != null ? fundRaising.getAmount() * euroRateCoeff : 0;
      totalAmountInEur += amountInEur;
      FundRaisingPerFundMetricsDto fundStat = new FundRaisingPerFundMetricsDto(fundRaising.getFundName());
      if (!statsPerFund.contains(fundStat)) {
        if (fundRaising.getAmount() != null) {
          fundStat.setAmount(amountInEur);
        }
        if (fundRaising.getHigh() != null) {
          fundStat.setHigh(fundRaising.getHigh() * euroRateCoeff);
        }
        if (fundRaising.getLow() != null) {
          fundStat.setLow(fundRaising.getLow() * euroRateCoeff);
        }
        statsPerFund.add(fundStat);
      } else {
        Integer index = statsPerFund.indexOf(fundStat);
        Double amount = fundRaising.getAmount() != null ? amountInEur : 0;
        Double high = fundRaising.getHigh() != null ? fundRaising.getHigh() * euroRateCoeff : 0;
        Double low = fundRaising.getLow() != null ? fundRaising.getLow() * euroRateCoeff : 0;
        statsPerFund.get(index).addAmounts(amount, high, low);
      }
    }

    return calculateFRMetricsPerFundPercentage(statsPerFund, totalAmountInEur);
  }

  @Transactional
  List<FundRaisingPerFundMetricsDto> calculateFRMetricsPerFundPercentage(List<FundRaisingPerFundMetricsDto> statsPerFund,
      Double totalAmountInEur) {
    for (FundRaisingPerFundMetricsDto fundRaisingPerFundMetricsDto : statsPerFund) {
      fundRaisingPerFundMetricsDto.setAmountPercentage((float) (fundRaisingPerFundMetricsDto.getAmount() / totalAmountInEur));
    }
    return statsPerFund;
  }

  @Transactional
  List<FundRaising> getFilteredFundRaisings(FundRaisingReportingFilterDto filter) {
    ResultListWrapper<FundRaising> fundRaisings = fundRaisingRepository.findFundRaisingCustom(filter.getFunds(), new ArrayList<>(),
        filter.getInvestors(), new ArrayList<>(), null, false);
    return new ArrayList<>(fundRaisings.getResults());

  }

  @Transactional
  List<FundShareholding> getFilteredFundShareholdings(FundRaisingReportingFilterDto filter) {
    ResultListWrapper<FundShareholding> fundShareholdings = fundShareholdingRepository.findFundShareholdingCustom(filter.getFunds(),
        filter.getInvestors(), null, false);
    return new ArrayList<>(fundShareholdings.getResults());

  }

  @Override
  @Transactional
  public List<FundRaisingPerInvestorMetricsDto> getFilteredInvestorsMetrics(FundRaisingReportingFilterDto filter) {
    List<FundRaising> fundRaisings = getFilteredFundRaisings(filter);
    List<FundRaisingPerInvestorMetricsDto> statsPerInvestor = new ArrayList<>();
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    Fund fund;
    double euroRateCoeff;
    Double amountInEur;
    Double totalAmountInEur = 0d;
    Currency currency;
    for (FundRaising fundRaising : fundRaisings) {
      fund = fundRaising.getFundName();
      currency = fund.getCurrency();
      euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
      amountInEur = fundRaising.getAmount() != null ? fundRaising.getAmount() * euroRateCoeff : 0;
      totalAmountInEur += amountInEur;
      FundRaisingPerInvestorMetricsDto investorStat = new FundRaisingPerInvestorMetricsDto(fundRaising.getInvestor());
      if (!statsPerInvestor.contains(investorStat)) {
        if (fundRaising.getAmount() != null) {
          investorStat.setAmount(amountInEur);
        }
        if (fundRaising.getHigh() != null) {
          investorStat.setHigh(fundRaising.getHigh() * euroRateCoeff);
        }
        if (fundRaising.getLow() != null) {
          investorStat.setLow(fundRaising.getLow() * euroRateCoeff);
        }
        statsPerInvestor.add(investorStat);
      } else {
        Integer index = statsPerInvestor.indexOf(investorStat);
        Double amount = fundRaising.getAmount() != null ? amountInEur : 0;
        Double high = fundRaising.getHigh() != null ? fundRaising.getHigh() * euroRateCoeff : 0;
        Double low = fundRaising.getLow() != null ? fundRaising.getLow() * euroRateCoeff : 0;
        statsPerInvestor.get(index).addAmounts(amount, high, low);
      }
    }

    return calculateFRMetricsPerInvestorPercentage(statsPerInvestor, totalAmountInEur);
  }

  @Transactional
  List<FundRaisingPerInvestorMetricsDto> calculateFRMetricsPerInvestorPercentage(List<FundRaisingPerInvestorMetricsDto> statsPerInvestor,
      Double totalAmountInEur) {
    for (FundRaisingPerInvestorMetricsDto fundRaisingPerInvestorMetricsDto : statsPerInvestor) {
      fundRaisingPerInvestorMetricsDto.setAmountPercentage((float) (fundRaisingPerInvestorMetricsDto.getAmount() / totalAmountInEur));
    }
    return statsPerInvestor;
  }

  @Override
  @Transactional
  public List<FundRaisingPerStatusMetricsDto> getFilteredStatusMetrics(FundRaisingReportingFilterDto filter) {
    List<FundRaising> fundRaisings = getFilteredFundRaisings(filter);
    List<FundRaisingPerStatusMetricsDto> statsPerStatus = new ArrayList<>();
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    Fund fund;
    double euroRateCoeff;
    Double amountInEur;
    Double totalAmountInEur = 0d;
    Currency currency;
    for (FundRaising fundRaising : fundRaisings) {
      fund = fundRaising.getFundName();
      currency = fund.getCurrency();
      euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
      amountInEur = fundRaising.getAmount() != null ? fundRaising.getAmount() * euroRateCoeff : 0;
      totalAmountInEur += amountInEur;
      FundRaisingPerStatusMetricsDto parameterStat = new FundRaisingPerStatusMetricsDto(fundRaising.getFundRaisingStatus());
      if (!statsPerStatus.contains(parameterStat)) {
        if (fundRaising.getAmount() != null) {
          parameterStat.setAmount(amountInEur);
        }
        if (fundRaising.getHigh() != null) {
          parameterStat.setHigh(fundRaising.getHigh() * euroRateCoeff);
        }
        if (fundRaising.getLow() != null) {
          parameterStat.setLow(fundRaising.getLow() * euroRateCoeff);
        }
        statsPerStatus.add(parameterStat);
      } else {
        Integer index = statsPerStatus.indexOf(parameterStat);
        Double amount = fundRaising.getAmount() != null ? amountInEur : 0;
        Double high = fundRaising.getHigh() != null ? fundRaising.getHigh() * euroRateCoeff : 0;
        Double low = fundRaising.getLow() != null ? fundRaising.getLow() * euroRateCoeff : 0;
        statsPerStatus.get(index).addAmounts(amount, high, low);
      }
    }
    Collections.sort(statsPerStatus);

    return calculateFRMetricsPerStatusPercentage(statsPerStatus, totalAmountInEur);
  }

  @Transactional
  List<FundRaisingPerStatusMetricsDto> calculateFRMetricsPerStatusPercentage(List<FundRaisingPerStatusMetricsDto> statsPerStatus,
      Double totalAmountInEur) {
    for (FundRaisingPerStatusMetricsDto fundRaisingPerStatusMetricsDto : statsPerStatus) {
      fundRaisingPerStatusMetricsDto.setAmountPercentage((float) (fundRaisingPerStatusMetricsDto.getAmount() / totalAmountInEur));
    }
    return statsPerStatus;
  }

  @Override
  @Transactional
  public List<FundRaisingPerInvestorStatusMetricsDto> getFilteredInvestorStatusMetrics(FundRaisingReportingFilterDto filter) {
    List<FundRaising> fundRaisings = getFilteredFundRaisings(filter);
    List<FundRaisingPerInvestorStatusMetricsDto> statsPerInvestorStatus = new ArrayList<>();
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    Fund fund;
    double euroRateCoeff;
    Double amountInEur;
    Double totalAmountInEur = 0d;
    Currency currency;
    for (FundRaising fundRaising : fundRaisings) {
      fund = fundRaising.getFundName();
      currency = fund.getCurrency();
      euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
      amountInEur = fundRaising.getAmount() != null ? fundRaising.getAmount() * euroRateCoeff : 0;
      totalAmountInEur += amountInEur;
      FundRaisingPerInvestorStatusMetricsDto parameterStat = new FundRaisingPerInvestorStatusMetricsDto(
          fundRaising.getInvestor().getStatus());
      if (!statsPerInvestorStatus.contains(parameterStat)) {
        if (fundRaising.getAmount() != null) {
          parameterStat.setAmount(amountInEur);
        }
        if (fundRaising.getHigh() != null) {
          parameterStat.setHigh(fundRaising.getHigh() * euroRateCoeff);
        }
        if (fundRaising.getLow() != null) {
          parameterStat.setLow(fundRaising.getLow() * euroRateCoeff);
        }
        statsPerInvestorStatus.add(parameterStat);
      } else {
        Integer index = statsPerInvestorStatus.indexOf(parameterStat);
        Double amount = fundRaising.getAmount() != null ? amountInEur : 0;
        Double high = fundRaising.getHigh() != null ? fundRaising.getHigh() * euroRateCoeff : 0;
        Double low = fundRaising.getLow() != null ? fundRaising.getLow() * euroRateCoeff : 0;
        statsPerInvestorStatus.get(index).addAmounts(amount, high, low);
      }
    }

    return calculateFRMetricsPerInvestorStatusPercentage(statsPerInvestorStatus, totalAmountInEur);
  }

  @Transactional
  List<FundRaisingPerInvestorStatusMetricsDto> calculateFRMetricsPerInvestorStatusPercentage(
      List<FundRaisingPerInvestorStatusMetricsDto> statsPerInvestorStatus, Double totalAmountInEur) {
    for (FundRaisingPerInvestorStatusMetricsDto fundRaisingPerInvestorStatusMetricsDto : statsPerInvestorStatus) {
      fundRaisingPerInvestorStatusMetricsDto.setAmountPercentage(
          (float) (fundRaisingPerInvestorStatusMetricsDto.getAmount() / totalAmountInEur));
    }
    return statsPerInvestorStatus;
  }

  @Transactional
  @Override
  public List<ReportingDistributionDto> getFundOwnershipByInvestorType(FundRaisingReportingFilterDto filter) {
    List<FundShareholding> fundShareholdingList = getFilteredFundShareholdings(filter);
    List<ReportingDistributionDto> fundOwnershipByInvestorType = new ArrayList<>();
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    Fund fund;
    double euroRateCoeff;
    Double amountInEur;
    Double totalAmountInEur = 0d;
    Currency currency;
    for (FundShareholding fundShareholding : fundShareholdingList) {
      try {
        if (Objects.nonNull(fundShareholding.getInvestor().getInvestorCategory())) {
          fund = fundShareholding.getFund();
          currency = fund.getCurrency();
          euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
          amountInEur = fundShareholding.getCommitment() != null ? fundShareholding.getCommitment() * euroRateCoeff : 0;
          totalAmountInEur += amountInEur;
          ReportingDistributionDto ownershipByInvestorCategory = new ReportingDistributionDto(
              fundShareholding.getInvestor().getInvestorCategory().getValue());
          if (!fundOwnershipByInvestorType.contains(ownershipByInvestorCategory)) {
            if (fundShareholding.getCommitment() != null) {
              ownershipByInvestorCategory.setAmount(amountInEur);
            }
            fundOwnershipByInvestorType.add(ownershipByInvestorCategory);
          } else {
            Integer index = fundOwnershipByInvestorType.indexOf(ownershipByInvestorCategory);
            Double amount = fundShareholding.getCommitment() != null ? amountInEur : 0;
            fundOwnershipByInvestorType.get(index).addAmounts(amount);
          }
        }
      } catch (Exception e) {
        continue;
      }
    }

    for (ReportingDistributionDto ownershipByInvestorType : fundOwnershipByInvestorType) {
      ownershipByInvestorType.setPercentage((float) (ownershipByInvestorType.getAmount() / totalAmountInEur));
    }

    return fundOwnershipByInvestorType;
  }

  @Transactional
  @Override
  public List<InvestorFundsOwnership> getTopFundOwners(FundRaisingReportingFilterDto filter) {
    List<FundShareholding> fundShareholdingList = getFilteredFundShareholdings(filter);
    List<InvestorFundsOwnership> topFundOwners = new ArrayList<>();
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    Fund fund;
    double euroRateCoeff;
    Double amountInEur;
    Double totalAmountInEur = 0d;
    Currency currency;
    for (FundShareholding fundShareholding : fundShareholdingList) {
      fund = fundShareholding.getFund();
      String fundName = fund.getShortName();
      currency = fund.getCurrency();
      euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
      amountInEur = fundShareholding.getCommitment() != null ? fundShareholding.getCommitment() * euroRateCoeff : 0;
      totalAmountInEur += amountInEur;
      String investorName = fundShareholding.getInvestor().getSummary().getName();
      InvestorFundsOwnership investorShare = new InvestorFundsOwnership(fundShareholding.getInvestor().getId(), investorName);
      if (!topFundOwners.contains(investorShare)) {
        investorShare.setFundName(fundName);
        if (fundShareholding.getCommitment() != null) {
          investorShare.setAmount(amountInEur);
        }
        topFundOwners.add(investorShare);
      } else {
        Integer index = topFundOwners.indexOf(investorShare);
        Double amount = fundShareholding.getCommitment() != null ? amountInEur : 0;
        topFundOwners.get(index).addAmounts(amount);
      }

    }

    for (InvestorFundsOwnership investorShare : topFundOwners) {
      investorShare.setPercentage((float) (investorShare.getAmount() / totalAmountInEur));
    }
    Collections.sort(topFundOwners, (o1, o2) -> o1.getAmount().compareTo(o2.getAmount()) <= 0 ? 1 : -1);
    return topFundOwners;
  }

  @Override
  public List<CommitmetReportingDto> getFundCommitmentByInvestor(FundRaisingReportingFilterDto filter) {
    List<CommitmetReportingDto> result = new ArrayList<>();
    Map<String, List<CommitmentChildReportingDto>> fundsByInvestor = new HashMap();
    List<FundShareholding> fundShareholdingList = getFilteredFundShareholdings(filter);
    for (FundShareholding fundShareholding : fundShareholdingList) {
      String investorName = fundShareholding.getInvestor().getSummary().getName();
      if (fundsByInvestor.get(investorName) == null) {
        fundsByInvestor.put(investorName, new ArrayList<>());
      }
      CommitmentChildReportingDto child = exist(fundShareholding.getFund().getShortName(), fundsByInvestor.get(investorName));
      if (child != null) {
        cumulate(fundShareholding.getCommitment(), child);
      } else {

        child = new CommitmentChildReportingDto(fundShareholding.getFund().getShortName(), fundShareholding.getCommitment(), investorName);
        fundsByInvestor.get(investorName).add(child);
      }
    }
    for (Map.Entry<String, List<CommitmentChildReportingDto>> entry : fundsByInvestor.entrySet()) {
      result.add(new CommitmetReportingDto(entry.getKey(), entry.getValue()));
    }
    return result;
  }

  private CommitmentChildReportingDto exist(String fundName, List<CommitmentChildReportingDto> children) {
    for (CommitmentChildReportingDto aChild : children) {
      if (aChild.getName().equals(fundName)) {
        return aChild;
      }
    }
    return null;
  }

  private void cumulate(Double commitment, CommitmentChildReportingDto child) {
    child.setAmount(child.getAmount() + commitment);
  }

  @Override
  public List<CommitmetReportingDto> getInvestorCommitmentByFund(FundRaisingReportingFilterDto filter) {
    List<CommitmetReportingDto> result = new ArrayList<>();
    Map<String, List<CommitmentChildReportingDto>> investorsByFund = new HashMap();
    List<FundShareholding> fundShareholdingList = getFilteredFundShareholdings(filter);
    for (FundShareholding fundShareholding : fundShareholdingList) {
      String investorName = fundShareholding.getInvestor().getSummary().getName();
      if (investorsByFund.get(fundShareholding.getFund().getShortName()) == null) {
        investorsByFund.put(fundShareholding.getFund().getShortName(), new ArrayList<>());
      }
      CommitmentChildReportingDto child = exist(investorName, investorsByFund.get(fundShareholding.getFund().getShortName()));
      if (child != null) {
        cumulate(fundShareholding.getCommitment(), child);
      } else {
        child = new CommitmentChildReportingDto(investorName, fundShareholding.getCommitment(), fundShareholding.getFund().getShortName());
        investorsByFund.get(fundShareholding.getFund().getShortName()).add(child);
      }
    }
    for (Map.Entry<String, List<CommitmentChildReportingDto>> entry : investorsByFund.entrySet()) {
      result.add(new CommitmetReportingDto(entry.getKey(), entry.getValue()));
    }
    return result;
  }

  @Override
  public List<ReportingDistributionPerStatusDto> getFundRaisingDistributionPerStatus(FundRaisingReportingFilterDto filter) {
    List<ReportingDistributionPerStatusDto> fundsDistributionPerStatusDto = new ArrayList<>();
    List<FundRaising> fundRaisings = getFilteredFundRaisings(filter);
    List<ParameterDto> parameterList = parameterTypesService.getCollectionByType(ParameterTypeEnum.FUND_RAISING_STATUS);
    for (ParameterDto parameterDto : parameterList) {
      ReportingDistributionPerStatusDto reportingDistributionPerStatusDto = new ReportingDistributionPerStatusDto(parameterDto.getValue(),
          fundRaisingRepository.countFiltredFundRaisingByStatus(fundRaisings, parameterDto.getId()));
      fundsDistributionPerStatusDto.add(reportingDistributionPerStatusDto);
    }
    return fundsDistributionPerStatusDto;
  }
}
