package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.cashflow.CashflowConfigurationDto;
import com.africinvest.erp.dto.cashflow.CashflowFieldsDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;

import java.util.List;

public interface ICashFlowParameterService {

  CashflowConfigurationDto getCashflowParametersConfigurationByInstrumentType(Integer revisionId, String instrumentType);

  CashflowConfigurationDto getCashflowFieldsByInstrumentType(Integer revisionId, String instrumentType);

  CashflowConfigurationDto saveCashflowParametersConfiguration(
      List<CashflowFieldsDto> configurationDto);

  List<InvestementCashflowTypeDto> getInvestementCashflowType();
}
