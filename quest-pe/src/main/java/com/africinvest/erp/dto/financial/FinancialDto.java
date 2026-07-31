package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.FinancialTypeDto;
import com.africinvest.erp.enumerations.EntryOrExitEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialDto {

  private CurrencyDto currency;

  private boolean consolidated;

  private EntryOrExitEnum entryOrExit;

  private CompanyNameDto company;

  private FinancialTypeDto financialType;

  private ParameterDto financialSector;

  private ParameterDto financialStatus;

  private String comment;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();

  private Long id;

  private Integer year;

  private Long previousFinancialId;

  private Long nextFinancialId;
}
