package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundGridHistory;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.dto.fund.FundPerformanceSimulationDto;
import com.africinvest.erp.repository.fund.FundGridHistoryRepository;
import com.africinvest.erp.service.Fund.IFundGridHistoryCalculationService;
import com.africinvest.erp.service.Fund.IFundService;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundGridHistoryCalculationServiceImpl implements IFundGridHistoryCalculationService {


  private final FundGridHistoryRepository fundGridHistoryRepository;

  private final IFundService fundService;

  @Transactional
  public void generateAndSaveAllFundGridHistories() {
    List<Fund> funds = fundService.geAllFunds();
    if (funds == null) {
      fundGridHistoryRepository.deleteAll();
      return;
    }
    fundGridHistoryRepository.deleteAll();
    List<FundGridHistory> result = fundService.calculateFundGrid(funds, (long) funds.size(), null, false)
        .getResults().stream()
        .map(fundGridDto -> toFundGridHistory(fundGridDto, funds))
        .filter(Objects::nonNull)
        .collect(Collectors.toList());
    if (!result.isEmpty()) {
      fundGridHistoryRepository.saveAll(result);
    }
  }

  public FundGridHistory toFundGridHistory(FundGridDto fundGridDto, List<Fund> funds) {
    FundGridHistory fundGridHistory = new FundGridHistory();
    if (fundGridDto != null) {
      FundPerformanceSimulationDto simulationDto = fundGridDto.getFundPerformance();

      fundGridHistory.setId(fundGridDto.getId());
      fundGridHistory.setDistributed(simulationDto.getDistributed());
      fundGridHistory.setDpi(simulationDto.getDpi() != null ?
          Double.valueOf(String.valueOf(simulationDto.getDpi())) : null);
      fundGridHistory.setPaidIn(simulationDto.getPaidIn());
      fundGridHistory.setResidualValue(simulationDto.getResidualValue());
      fundGridHistory.setRvpi(simulationDto.getRvpi() != null ?
          Double.valueOf(String.valueOf(simulationDto.getRvpi())) : null);
      fundGridHistory.setTvpi(simulationDto.getTvpi() != null ?
          Double.valueOf(String.valueOf(simulationDto.getTvpi())) : null);
      fundGridHistory.setGrossIrr(fundGridDto.getGrossIrr());
      fundGridHistory.setGrossMoic(
          Double.valueOf(String.valueOf(fundGridDto.getGrossMoic())));
      fundGridHistory.setInvestedCapital(fundGridDto.getInvestedCapital());
      fundGridHistory.setNetIrr(fundGridDto.getNetIrr());
      fundGridHistory.setRealizedValue(fundGridDto.getRealizedValue());
      fundGridHistory.setTotalValue(fundGridDto.getTotalValue());
      fundGridHistory.setTotalCommitment(fundGridDto.getTotalCommitment());
      fundGridHistory.setUnrealizedValue(fundGridDto.getUnrealizedValue());
      fundGridHistory.setRealizedPtfGL(fundGridDto.getRealizedPtfGL());
      fundGridHistory.setUnrealizedPtfGL(fundGridDto.getUnrealizedPtfGL());
      fundGridHistory.setNav(fundGridDto.getNav());
      fundGridHistory.setCalculationDate(new Date());
      fundGridHistory.setRegulatoryMinEmploymentRatio(fundGridDto.getRegulatoryMinEmploymentRatio());
      fundGridHistory.setRegulatoryMinEmploymentAmount(fundGridDto.getRegulatoryMinEmploymentAmount());
      fundGridHistory.setRegulatoryEffectiveEmploymentAmount(fundGridDto.getRegulatoryEffectiveEmploymentAmount());
      fundGridHistory.setRegulatoryEffectiveEmploymentRatio(fundGridDto.getRegulatoryEffectiveEmploymentRatio());
      fundGridHistory.setRegulatoryRemainingToInvestAmount(fundGridDto.getRegulatoryRemainingToInvestAmount());

      fundGridHistory.setFiscalMinEmploymentRatio(fundGridDto.getFiscalMinEmploymentRatio());
      fundGridHistory.setFiscalMinEmploymentAmount(fundGridDto.getFiscalMinEmploymentAmount());
      fundGridHistory.setFiscalEffectiveEmploymentAmount(fundGridDto.getFiscalEffectiveEmploymentAmount());
      fundGridHistory.setFiscalEffectiveEmploymentRatio(fundGridDto.getFiscalEffectiveEmploymentRatio());
      fundGridHistory.setFiscalRemainingToInvestAmount(fundGridDto.getFiscalRemainingToInvestAmount());

      fundGridHistory.setOffCatalogMaxEmploymentRatio(fundGridDto.getOffCatalogMaxEmploymentRatio());
      fundGridHistory.setOffCatalogMaxEmploymentAmount(fundGridDto.getOffCatalogMaxEmploymentAmount());
      fundGridHistory.setOffCatalogEffectiveEmploymentAmount(fundGridDto.getOffCatalogEffectiveEmploymentAmount());
      fundGridHistory.setOffCatalogEffectiveEmploymentRatio(fundGridDto.getOffCatalogEffectiveEmploymentRatio());
      fundGridHistory.setOffCatalogRemainingAvailableAmount(fundGridDto.getOffCatalogRemainingAvailableAmount());

      fundGridHistory.setFreeMaxEmploymentRatio(fundGridDto.getFreeMaxEmploymentRatio());
      fundGridHistory.setFreeMaxEmploymentAmount(fundGridDto.getFreeMaxEmploymentAmount());
      fundGridHistory.setFreeEffectiveEmploymentAmount(fundGridDto.getFreeEffectiveEmploymentAmount());
      fundGridHistory.setFreeEffectiveEmploymentRatio(fundGridDto.getFreeEffectiveEmploymentRatio());
      fundGridHistory.setFreeRemainingAvailableAmount(fundGridDto.getFreeRemainingAvailableAmount());

      fundGridHistory.setOcaMaxEmploymentRatio(fundGridDto.getOcaMaxEmploymentRatio());
      fundGridHistory.setOcaMaxEmploymentAmount(fundGridDto.getOcaMaxEmploymentAmount());
      fundGridHistory.setOcaEffectiveEmploymentAmount(fundGridDto.getOcaEffectiveEmploymentAmount());
      fundGridHistory.setOcaEffectiveEmploymentRatio(fundGridDto.getOcaEffectiveEmploymentRatio());
      fundGridHistory.setOcaRemainingAvailableAmount(fundGridDto.getOcaRemainingAvailableAmount());

      fundGridHistory.setOcaCatalogMaxEmploymentRatio(fundGridDto.getOcaCatalogMaxEmploymentRatio());
      fundGridHistory.setOcaCatalogMaxEmploymentAmount(fundGridDto.getOcaCatalogMaxEmploymentAmount());
      fundGridHistory.setOcaCatalogEffectiveEmploymentAmount(fundGridDto.getOcaCatalogEffectiveEmploymentAmount());
      fundGridHistory.setOcaCatalogEffectiveEmploymentRatio(fundGridDto.getOcaCatalogEffectiveEmploymentRatio());
      fundGridHistory.setOcaCatalogRemainingAvailableAmount(fundGridDto.getOcaCatalogRemainingAvailableAmount());
      funds.forEach(fund -> {
        if (fund.getId().equals(fundGridHistory.getId())) {
          fundGridHistory.setFund(fund);
        }
      });
    }
    return fundGridHistory;
  }
}
