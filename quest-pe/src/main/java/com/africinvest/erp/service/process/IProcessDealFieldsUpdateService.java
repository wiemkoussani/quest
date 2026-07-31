package com.africinvest.erp.service.process;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.FillFieldsFormTask;
import com.africinvest.erp.domain.workflow.ProcessMandatoryFieldsDefinition;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;

public interface IProcessDealFieldsUpdateService {

  void updateDealMainTerms(FillFieldsFormTask fillFieldsFormTask,
      DealDetailsDto dealDetails);

  void updateDealCompanyKeyDates(FillFieldsFormTask fillFieldsFormTask,
      CompanyDetailsDto companyDetails);

  void updateDealIcApprovals(FillFieldsFormTask fillFieldsFormTask,
      DealDetailsDto dealDetails);

  void updateDealFields(ProcessMandatoryFieldsDefinition processMandatoryFieldsDef,
      DealDetailsDto dealDetails, Deal deal);
}
