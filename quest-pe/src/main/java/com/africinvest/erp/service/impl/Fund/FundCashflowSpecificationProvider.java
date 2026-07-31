package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.InvestementCashflowTypeMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoDto;
import com.africinvest.erp.dto.fund.FundCashflowFilterDto;
import com.africinvest.erp.dto.fund.SubFundDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.repository.specification.FundCashflowSpecification;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundCashflowSpecificationProvider implements IFundCashflowSpecificationProvider {

  private final InvestementCashflowTypeMapper investementCashflowTypeMapper;

  private List<String> searchFields =
      new ArrayList<>(
          Arrays.asList("company.name", "fund.shortName", "transactionNature.code", "description"));

  @Override
  public FundCashflowSpecification getCashflowSpecification(
      FundCashflowFilterDto filter, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    List<Long> funds = new ArrayList<>();
    List<Long> subFunds = new ArrayList<>();
    List<InvestementCashflowType> transaction = new ArrayList<>();
    List<Long> companies = new ArrayList<>();
    List<Long> instruments = new ArrayList<>();

    for (AfricinvestEntityDto dto : filter.getFund()) {
      funds.add(dto.getId());
    }
    if(filter.getSubFund()!=null)
    {
      for (SubFundDto dto : filter.getSubFund()) {
        subFunds.add(dto.getId());
      }
    }

    for (InvestementCashflowTypeDto dto : filter.getTransactionNature()) {
      transaction.add(
          investementCashflowTypeMapper.investementCashflowTypeDtoToInvestementCashflowType(dto));
    }

    for (AfricinvestEntityDto dto : filter.getCompanies()) {
      companies.add(dto.getId());
    }
    for (InstrumentInfoDto instrument : filter.getInstruments()) {
      instruments.add(instrument.getId());
    }

    return new FundCashflowSpecification(
        funds,
        subFunds,
        transaction,
        companies,
        filter.getStartDate(),
        filter.getEndDate(),
        filter.getLastValuation(),
        filter.getValuationOnly(),
        filter.isIncludeValuation(),
        instruments,
        filter.getInstrumentType(),
        filter.getInvestmentScope()
    );
  }
}
