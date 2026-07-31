package com.africinvest.erp.service.Workflow;

import com.africinvest.erp.dto.company.CompanyStatusDefinitionDto;
import org.springframework.transaction.annotation.Transactional;

public interface ICompanyWorkflowService {

  @Transactional
  CompanyStatusDefinitionDto updateCompanyStatusConfiguration(
      CompanyStatusDefinitionDto companyStatusDefinitionDto) throws NullPointerException;

  CompanyStatusDefinitionDto getLastCompanyStatusDefinition()
      throws NullPointerException;

}
