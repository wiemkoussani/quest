package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.parameter.FundStatusParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.parameter.FundStatusParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class FundImportParameters {

  private final ParameterRepository parameterRepository;
  private final FundRepository fundRepository;
  private final ImportCheckDataService importCheckDataservice;
  private final FundStatusParameterRepository fundStatusParameterRepository;

  public boolean checkNameExistence(String name, Set<String> names) {
    return fundRepository.countByName(name) > 0 || names.contains(name);
  }

  public boolean checkShortNameExistence(String shortName, Set<String> names) {
    return fundRepository.countByShortName(shortName) > 0 || names.contains(shortName);
  }

  public Parameter getFundType(ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<Parameter> fundTypes = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(), ParameterTypeEnum.FUND_TYPE);
    return importCheckDataservice.checkArraySize(errorInfo, fundTypes.size()) ? fundTypes.get(0)
        : null;
  }

  public FundStatusParameter getFundStatus(ImportErrorInfo errorInfo)
      throws NotUniqueResultException, ResultNotFoundException, MandatoryFieldException, IOException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<FundStatusParameter> fundStatus = fundStatusParameterRepository.findListByValue(
        errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, fundStatus.size()) ? fundStatus.get(0)
        : null;
  }

  public Parameter getFundLegalForm(ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<Parameter> params = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(), ParameterTypeEnum.LEGAL_FORM);
    return importCheckDataservice.checkArraySize(errorInfo, params.size()) ? params.get(0) : null;
  }
}
