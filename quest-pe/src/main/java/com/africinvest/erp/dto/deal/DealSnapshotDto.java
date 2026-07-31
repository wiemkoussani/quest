package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionShortDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealSnapshotDto {

  private Long id;

  private String dealName;

  private CompanyNameDto companyName;

  private ParameterDto Sector;

  private LocationDto countryHQ;

  private Double fundInvestmentSize;

  private CurrencyDto currency;

  private String businessDescription;

  private String companyDescription;


  private String soughtTransaction;

  private WorkflowDefinitionShortDto workflowDefinition;

  private String currentStatus;

  private boolean isConfidential;

  private InvestmentTypeDto investmentType;

  private List<GICSDto> sectors;

  private Long fundId;


  public DealSnapshotDto() {
  }
}
