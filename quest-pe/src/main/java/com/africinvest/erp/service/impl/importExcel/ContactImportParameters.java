package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ContactImportParameters {

  private final ImportCheckDataService importCheckDataservice;
  private final ParameterRepository parameterRepository;

  public Parameter getJobTitle(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> jobs = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(), ParameterTypeEnum.CONTACT_JOB);
    return importCheckDataservice.checkArraySize(errorInfo, jobs.size()) ? jobs.get(0) : null;
  }

  public Parameter getNationality(String value) {
    List<Parameter> nationalityParameter = parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
        ParameterTypeEnum.CONTACT_NATIONALITY);
    if (nationalityParameter.size() == 1) {
      return nationalityParameter.get(0);
    } else if (nationalityParameter.isEmpty()) {
      throw new ParameterNotFoundException("Nationality Parameter  Not Found");
    } else {
      throw new DuplicatedParameterException("Nationality Parameter Duplicated");
    }
  }

  public Parameter getPromoterJobTitleParameter() {
    String JOB_TITLE_PROMOTER_PARAMETER_VALUE = "Promoteur";
    List<Parameter> jobTitleParameter = parameterRepository.findParameterByValueAndTypeAndActiveTrue(JOB_TITLE_PROMOTER_PARAMETER_VALUE,
        ParameterTypeEnum.CONTACT_JOB);
    if (jobTitleParameter.size() == 1) {
      return jobTitleParameter.get(0);
    } else if (jobTitleParameter.isEmpty()) {
      throw new ParameterNotFoundException("Job Title Parameter  Not Found");
    } else {
      throw new DuplicatedParameterException("Job tTitle Parameter Duplicated");
    }
  }
}
