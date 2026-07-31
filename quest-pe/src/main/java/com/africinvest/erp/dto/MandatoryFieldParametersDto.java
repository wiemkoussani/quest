package com.africinvest.erp.dto;

import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MandatoryFieldParametersDto {

  private List<OverviewFieldsDto> overviewFieldsDtos;

  private List<CompanyKeyDateParameterDto> companyKeyDateParameterDtos;

  private List<ParameterDto> mainTerms;

  private List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypes;
}
