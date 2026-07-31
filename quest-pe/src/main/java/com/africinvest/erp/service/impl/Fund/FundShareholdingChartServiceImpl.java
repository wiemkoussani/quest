package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.dto.fundRaising.FundShareholdingChartDTO;
import com.africinvest.erp.service.Fund.IFundShareholdingChartService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundShareholdingChartServiceImpl implements IFundShareholdingChartService {

  private final FundMapper fundMapper;
  private final FundUtilsService fundUtilsService;


  @Override
  @Transactional
  public List<FundShareholdingChartDTO> getFundShareholdingChartByFundIdAndInvestorName(Long id, String investorName,
      Integer revisionId, Date calculationDate) {
    List<FundShareholding> fundShareholdings;

    fundShareholdings = fundUtilsService.findFundShareholdingsAtSpecificRevisionPage(id, revisionId);
    List<FundShareholdingChartDTO> result = getFundShareholdingChartDTOS(calculationDate, fundShareholdings);
    if (investorName != null) {
      result = result.stream().filter(res -> res.getShortName().toUpperCase().contains(investorName.toUpperCase())).toList();
    }

    return result;

  }

  @Override
  @Transactional
  public List<FundShareholdingChartDTO> getFundShareholdingChartByFundId(Long id,
      Integer revisionId, Date calculationDate) {
    List<FundShareholding> fundShareholdings = fundUtilsService.findFundShareholdingsAtSpecificRevisionPage(id,
        revisionId);
    return getFundShareholdingChartDTOS(calculationDate, fundShareholdings);

  }

  private List<FundShareholdingChartDTO> getFundShareholdingChartDTOS(Date calculationDate, List<FundShareholding> fundShareholdings) {
    List<FundShareholdingChartDTO> fundShareholdingChartDtoList = new ArrayList<>();
    double totalCommitments = 0;
    for (FundShareholding shareholding : fundShareholdings) {
      totalCommitments += shareholding.getCommitment();
      if (shareholding.getClosingDate().getTime() <= calculationDate.getTime()) {
        FundShareholdingChartDTO shareholdingChartDto = fundMapper.fundShareholdingToFundShareholdingChartDto(
            shareholding);
        AfricinvestEntitySummary relatedInvestorSummary = shareholding.getInvestor().getSummary();
        shareholdingChartDto.setShortName(relatedInvestorSummary.getName());
        shareholdingChartDto.setTotalCommitment(shareholding.getCommitment());
        fundShareholdingChartDtoList.add(shareholdingChartDto);

      }
    }
    // calculate commitment portions
    if (Math.abs(totalCommitments) > 0) {
      for (FundShareholdingChartDTO fundShareholdingChartDto : fundShareholdingChartDtoList) {
        float commitmentPortion = (float) (fundShareholdingChartDto.getTotalCommitment() / totalCommitments);
        fundShareholdingChartDto.setCommitmentPortion(
            Math.round(commitmentPortion * 1e4f) / 1e4f);  // Round the float value to four decimal places

      }
    }
    return fundShareholdingChartDtoList;
  }

}
