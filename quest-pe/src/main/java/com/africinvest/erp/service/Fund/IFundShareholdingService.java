package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.FundShareholdingDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingInvestorVehicleDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingParametersDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStats;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

public interface IFundShareholdingService {

  public FundShareholdingDto saveFundShareholdingAndUpdateTotalCommitment(FundShareholdingInvestorVehicleDto fund);

    @Transactional
    void recalculateFundLastSubscriptionDate(Fund fund);

    public FundShareholdingDto getFundShareholdingById(Long fundId);

  @Transactional
  ResultListWrapper<FundShareholdingDto> getFundShareholdingsByInvestorId(Long investorId, Date calculationDate);

  public FundShareholdingDto getFundShareholdingById(Long entityId, Integer revisionNumber);

  public ResultListWrapper<FundShareholdingInvestorVehicleDto> getFundShareholdingPage(int pageNumber,
      int itemPerPage);


  @Transactional
  ResultListWrapper<FundShareholdingInvestorVehicleDto> getFundShareholdingByFundIdAndInvestorName(Long id, String investorName,
      Integer revisionId, Date calculationDate
  );


  ShareholdingStats getShareholdingStats(CapitalCallAndDist capCallDist, ShareholdingStats stats);

  public FundShareholdingParametersDto getFundShareholdingParameters();

  public void deleteFundShareholding(Long id);


  public ResultListWrapper<FundShareholdingDto> getFundShareholdingsByInvestorIdPage(Long investorId,
      int page,
      int itemPerPage, Date calculationDate);


    List<FundShareholdingInvestorVehicleDto> getFundShareholdingByFundIdAndInvestorId(Long fundId, Long investorId);
}
