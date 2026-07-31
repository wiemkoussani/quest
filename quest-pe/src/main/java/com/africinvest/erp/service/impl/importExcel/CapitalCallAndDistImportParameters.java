package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.parameter.InvestorCashflowTypeRepository;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@SuppressWarnings("unused")
public class CapitalCallAndDistImportParameters {

  private final ImportCheckDataService importCheckDataservice;

  private final InvestorCashflowTypeRepository investorCashflowTypeRepository;

  public InvestorCashflowType getCashFlowType(ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<InvestorCashflowType> cashFlowTypes = investorCashflowTypeRepository.findByCodeAndActiveTrue(
        errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, cashFlowTypes.size())
        ? cashFlowTypes.get(0) : null;
  }
}
