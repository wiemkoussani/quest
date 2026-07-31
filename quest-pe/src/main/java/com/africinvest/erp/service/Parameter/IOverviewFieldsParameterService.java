package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.MandatoryFieldParametersDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.deal.IcApprovalDto;
import com.africinvest.erp.dto.workflow.OverviewConfigurationParametersDto;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IOverviewFieldsParameterService {

  MandatoryFieldParametersDto getAllProcessOverviewFields(String lang);

  MandatoryFieldParametersDto getAllOverviewFieldsByVisibility(Long id);

  MandatoryFieldParametersDto getAllOverviewFieldsParameters();

  @Transactional
  OverviewConfigurationParametersDto getOverviewConfigurationParametersByCustomWorkflowId(
      Long customWorkflowId)
      throws WorkflowDefinitionNotFoundException;

  @Transactional
  OverviewConfigurationParametersDto getOverviewConfigurationParameters()
      throws WorkflowDefinitionNotFoundException;

  @Transactional
  List<ICApprovalInstrumentTypeDto> getICApprovalInstrumentType();

  List<IcApprovalDto> getIcApprovalDealRelatedParameters(Long dealId);
}
