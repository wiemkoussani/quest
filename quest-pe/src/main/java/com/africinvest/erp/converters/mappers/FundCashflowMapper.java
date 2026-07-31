package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.Cashflow.CashflowFieldValuesLiteMapper;
import com.africinvest.erp.converters.mappers.Cashflow.CashflowFieldValuesMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.financialInstrument.InstrumentInfoMapper;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.dto.cashflow.FundCashflowModelDTO;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.fund.FundCashflowGridDto;
import com.africinvest.erp.dto.fund.FundCashflowLiteDto;
import com.africinvest.erp.dto.loan.LoanPortionShortcutDto;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {CompanyMapper.class, FundMapper.class,
    ParameterMapper.class,CommitteeMapper.class,SubFundMapper.class,CommitteeMapper.class,
    InvestementCashflowTypeMapper.class, LoanMapper.class, CurrencyMapper.class,
    DocumentMapper.class, DealOverviewMapper.class, InstrumentInfoMapper.class, CashflowFieldValuesMapper.class, CashflowFieldValuesLiteMapper.class})
public abstract class FundCashflowMapper {

  @Autowired
  protected LoanMapper loanMapper;

  @Mapping(target = "description", source = "desciption")
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "workings", ignore = true)
  @Mapping(target = "instrument", ignore = true)
  public abstract FundCashflow fundCashflowDtoToFundCashflow(FundCashflowDto fund);

  @Mapping(target = "desciption", source = "description")
  @Mapping(target = "selectedLoanPortion", source = "fundCashflow", qualifiedByName = "getLoanPortionShortcutDtoFromFundCashflow")
  public abstract FundCashflowDto fundCashflowToFundCashflowDto(FundCashflow fundCashflow);

    @Mapping(target = "desciption", source = "description")
    @Mapping(target = "selectedLoanPortion", source = "fundCashflow", qualifiedByName = "getLoanPortionShortcutDtoFromFundCashflow")
    public abstract FundCashflowLiteDto fundCashflowToFundCashflowLiteDto(FundCashflow fundCashflow);

  public abstract List<FundCashflowDto> fundCashflowListToFundCashflowDtoList(List<FundCashflow> fundCashflows);

  @Mapping(target = "desciption", source = "description")
  @Mapping(target = "fundName", source = "fund")
  public abstract FundCashflowGridDto fundCashflowToFundCashflowGridDto(FundCashflow fund);

  @Mapping(target = "cashflowFieldValues", source = "cashflowFieldValues")
  public abstract FundCashflowModelDTO fundCashflowToFundCashflowModelDTO(FundCashflow fund);

  @Mapping(target = "cashflowFieldValues", source = "cashflowFieldValues")
  public abstract FundCashflow fundCashflowModelDTOToFundCashflow(FundCashflowModelDTO fund);


  @Mapping(target = "description", source = "description")
  @Mapping(target = "fundName", source = "fund")
  public abstract List<FundCashflowModelDTO> fundCashflowListToCashflowGptList(List<FundCashflow> fund);


  @Named("getLoanPortionShortcutDtoFromFundCashflow")
  protected LoanPortionShortcutDto getLoanPortionShortcutDtoFromFundCashflow(FundCashflow fund) {
    if (fund.getLoanPortion() != null && fund.getLoanPortion().getLoan() != null) {
      LoanPortionShortcutDto portionDto = loanMapper.loanPortionToLoanPortionShortcutDto(
          fund.getLoanPortion());
      portionDto.setLoan(loanMapper.loanToLoanShortcutDto(fund.getLoanPortion().getLoan()));
      return portionDto;
    }
    return null;
  }


}
