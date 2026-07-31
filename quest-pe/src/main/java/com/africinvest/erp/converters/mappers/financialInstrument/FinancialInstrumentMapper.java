package com.africinvest.erp.converters.mappers.financialInstrument;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.CurrencyMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.financialInstrument.ActionInstrument;
import com.africinvest.erp.domain.financialInstrument.BondInstrument;
import com.africinvest.erp.domain.financialInstrument.GrantInstrument;
import com.africinvest.erp.domain.financialInstrument.InvestVehicleActionInstrument;
import com.africinvest.erp.domain.financialInstrument.LoanInstrument;
import com.africinvest.erp.domain.financialInstrument.ObligationInstrument;
import com.africinvest.erp.domain.financialInstrument.OffBalanceSheetInstrument;
import com.africinvest.erp.dto.financialInstrument.ActionInstrumentDto;
import com.africinvest.erp.dto.financialInstrument.BondInstrumentDto;
import com.africinvest.erp.dto.financialInstrument.GrantInstrumentDto;
import com.africinvest.erp.dto.financialInstrument.InvestVehicleActionInstrumentDto;
import com.africinvest.erp.dto.financialInstrument.LoanInstrumentDto;
import com.africinvest.erp.dto.financialInstrument.ObligationInstrumentDto;
import com.africinvest.erp.dto.financialInstrument.OffBalanceSheetInstrumentDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {DocumentMapper.class, CompanyMapper.class, CurrencyMapper.class,
    StandardCharacteristicMapper.class, SpecificCharacteristicsMapper.class})
public interface FinancialInstrumentMapper {

  ActionInstrument actionInstrumentDtoToActionInstrument(ActionInstrumentDto actionInstrumentDto);

  BondInstrument bondInstrumentDtoToBondInstrument(BondInstrumentDto bondInstrumentDto);

  GrantInstrument grantInstrumentDtoToGrantInstrument(GrantInstrumentDto grantInstrumentDto);

  InvestVehicleActionInstrument investVehicleActionInstrumentDtoToInvestVehicleActionInstrument(
      InvestVehicleActionInstrumentDto investVehicleActionInstrumentDto);

  LoanInstrument loanInstrumentDtoToLoanInstrument(LoanInstrumentDto loanInstrumentDto);

  ObligationInstrument obligationInstrumentDtoToObligationInstrument(ObligationInstrumentDto obligationInstrumentDto);

  OffBalanceSheetInstrument offBalanceSheetInstrumentDtoToOffBalanceSheetInstrument(
      OffBalanceSheetInstrumentDto offBalanceSheetInstrumentDto);

  ActionInstrumentDto actionInstrumentToActionInstrumentDto(ActionInstrument actionInstrument);

  BondInstrumentDto bondInstrumentToBondInstrumentDto(BondInstrument bondInstrument);

  GrantInstrumentDto grantInstrumentToGrantInstrumentDto(GrantInstrument grantInstrument);

  InvestVehicleActionInstrumentDto investVehicleActionInstrumentToInvestVehicleActionInstrumentDto(
      InvestVehicleActionInstrument investVehicleActionInstrument);

  LoanInstrumentDto loanInstrumentToLoanInstrumentDto(LoanInstrument loanInstrument);

  ObligationInstrumentDto obligationInstrumentToObligationInstrumentDto(ObligationInstrument obligationInstrument);

  OffBalanceSheetInstrumentDto offBalanceSheetInstrumentToOffBalanceSheetInstrumentDto(OffBalanceSheetInstrument offBalanceSheetInstrument);
}
