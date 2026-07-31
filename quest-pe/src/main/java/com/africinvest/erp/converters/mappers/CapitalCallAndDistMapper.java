package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.cashflow.CapitalCallInsightDto.CapitalCallAndDistGpt;
import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, FundMapper.class, SubFundMapper.class,
    InvestorCashflowTypeMapper.class, InvestorMapper.class, AfricinvestEntityMapper.class, LoanMapper.class,CurrencyMapper.class})

public abstract class CapitalCallAndDistMapper {

  @Autowired
  protected InvestorRepository investorRepository;

  @Autowired
  protected AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;


  @Mapping(target = "date", source = "date", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "investor", source = "investor.id", qualifiedByName = "getInvestorSummary")
  public abstract CapitalCallAndDistDto capitalCallAndDistToCapitalCallAndDistDto(
      CapitalCallAndDist capitalCall);


  @Mapping(target = "date", source = "date", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "investor", source = "investor.id", qualifiedByName = "getInvestorById")
  public abstract CapitalCallAndDist capitalCallAndDistDtoToCapitalCallAndDist(
      CapitalCallAndDistDto capitalCallDto);

  @Mapping(target = "date", source = "date", qualifiedByName = "convertDateToTimestamp")
  public abstract CapitalCallAndDistGpt capitalCallAndDistToCapitalCallAndDistGpt(
      CapitalCallAndDist capitalCall);

  @Mapping(target = "date", source = "date", qualifiedByName = "convertDateToTimestamp")
  public abstract List<CapitalCallAndDistGpt> capitalCallAndDistListToCapitalCallAndDistGptList(
      List<CapitalCallAndDist> capitalCallList);

  @Named("getInvestorById")
  protected Investor getInvestorById(Long id) {
    return investorRepository.findById(id).orElse(null);
  }

  @Named("getInvestorSummary")
  protected AfricinvestEntitySummary getInvestorSummary(Long id) {
    return africinvestEntitySummaryRepository.findById(id).orElse(null);
  }


}
