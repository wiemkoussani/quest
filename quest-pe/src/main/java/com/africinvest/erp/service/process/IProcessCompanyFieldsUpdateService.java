package com.africinvest.erp.service.process;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.workflow.ProcessMandatoryFieldsDefinition;
import com.africinvest.erp.dto.company.CompanyDetailsDto;

public interface IProcessCompanyFieldsUpdateService {

  void updateCompanyFields(
      ProcessMandatoryFieldsDefinition processMandatoryFieldsDefinition,
      CompanyDetailsDto companyDetails,
      Company company);
}
