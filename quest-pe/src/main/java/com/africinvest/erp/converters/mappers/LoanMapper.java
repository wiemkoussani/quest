package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.loan.LoanConfiguration;
import com.africinvest.erp.domain.loan.LoanPortion;
import com.africinvest.erp.dto.loan.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CompanyMapper.class, FundMapper.class,
    ReceivableMapper.class, ParameterMapper.class, SPVMapper.class,
    InvestementCashflowTypeMapper.class, InvestorCashflowTypeMapper.class, CurrencyMapper.class, AfricinvestEntityMapper.class, SubmittedFormMapper.class})

public interface LoanMapper {

  @Mapping(target = "company", ignore = true)
  LoanDto loanToLoanDto(Loan loan);

  LoanLiteDto loanToLoanLiteDto(Loan loan);

  LoanModelDTO loanToLoanModelDTO(Loan loan);
  Loan loanModelDTOToloan(LoanModelDTO loanModelDTO);



  @Mapping(target = "company", ignore = true)
  List<LoanDto> loanListToLoanDtoList(List<Loan> loans);

  @Mapping(target = "company", ignore = true)
  List<Loan> loanDtoListToLoanList(List<LoanDto> loans);


  @Mapping(target = "company", ignore = true)
  @Mapping(target = "portions", ignore = true)
  Loan loanDtoToLoan(LoanDto loanDto);

  Loan loanLiteDtoToLoan(LoanLiteDto loanDto);


  @Mapping(target = "loan", ignore = true)
  LoanPortion loanPortionDtoToLoanPortion(LoanPortionDto loanPortionDto);

  List<LoanPortion> loanPortionDtoListToLoanPortionList(List<LoanPortionDto> loanPortionDto);

  @Mapping(target = "receivableDto", source = "receivable")
  LoanPortionDto loanPortionToLoanPortionDto(LoanPortion loanPortion);


  LoanShortcutDto loanToLoanShortcutDto(Loan loan);


  @Mapping(target = "loan", ignore = true)
  LoanPortionShortcutDto loanPortionToLoanPortionShortcutDto(LoanPortion loanPortion);


  LoanConfiguration loanConfigurationDtoToLoanConfiguration(
      LoanConfigurationDto loanConfigurationDto);


  LoanConfigurationDto loanConfigurationToLoanConfigurationDto(LoanConfiguration loanConfiguration);

  List<LoanConfigurationDto> loanConfigurationListToLoanConfigurationDtoList(List<LoanConfiguration> loanConfiguration);
}
