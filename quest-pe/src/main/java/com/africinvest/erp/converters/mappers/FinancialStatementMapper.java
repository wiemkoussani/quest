package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.financial.CashflowsStatement;
import com.africinvest.erp.domain.financial.ChangesInNetAssetsStatement;
import com.africinvest.erp.domain.financial.ComprehensiveIncomeStatement;
import com.africinvest.erp.domain.financial.FinancialPositionStatement;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.financial.CashflowsStatementDto;
import com.africinvest.erp.dto.financial.ChangesInNetAssetsStatementDto;
import com.africinvest.erp.dto.financial.ComprehensiveIncomeStatementDto;
import com.africinvest.erp.dto.financial.FinancialPositionStatementDto;
import com.africinvest.erp.repository.fund.FundRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {FundMapper.class})

public abstract class FinancialStatementMapper {

  @Autowired
  protected FundRepository fundRepository;


  @Mapping(target = "fund", source = "fund.id", qualifiedByName = "getFundById")
  public abstract FinancialPositionStatement financialPositionStatementDtoToFinancialPositionStatement(
      FinancialPositionStatementDto dto);


  public abstract FinancialPositionStatementDto financialPositionStatementToFinancialPositionStatementDto(
      FinancialPositionStatement statement);


  @Mapping(target = "fund", source = "fund.id", qualifiedByName = "getFundById")
  public abstract ComprehensiveIncomeStatement comprehensiveIncomeStatementDtoToComprehensiveIncomeStatement(
      ComprehensiveIncomeStatementDto dto);


  public abstract ComprehensiveIncomeStatementDto comprehensiveIncomeStatementToComprehensiveIncomeStatementDto(
      ComprehensiveIncomeStatement statement);


  @Mapping(target = "fund", source = "fund.id", qualifiedByName = "getFundById")
  public abstract ChangesInNetAssetsStatement changesInNetAssetsStatementDtoToChangesInNetAssetsStatement(
      ChangesInNetAssetsStatementDto dto);


  public abstract ChangesInNetAssetsStatementDto changesInNetAssetsStatementToChangesInNetAssetsStatementDto(
      ChangesInNetAssetsStatement statement);


  @Mapping(target = "fund", source = "fund.id", qualifiedByName = "getFundById")
  public abstract CashflowsStatement cashflowsStatementDtoToCashflowsStatement(
      CashflowsStatementDto dto);


  public abstract CashflowsStatementDto cashflowsStatementToCashflowsStatementDto(
      CashflowsStatement statement);

  @Named("getFundById")
  protected Fund getFundById(Long id) {
    return fundRepository.findById(id).orElse(null);
  }


}
