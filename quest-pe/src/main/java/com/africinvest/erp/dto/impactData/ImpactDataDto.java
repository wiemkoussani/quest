package com.africinvest.erp.dto.impactData;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.enumerations.EntryOrExitEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImpactDataDto {

  private CurrencyDto currency;

  private CompanyNameDto company;

  private EntryOrExitEnum entryOrExit;

  private ParameterDto financialSector;

  private Long id;

  private List<ImpactDataIndicatorValueDto> otherIndicators = new ArrayList<ImpactDataIndicatorValueDto>();

  private List<ImpactAccidentsDto> impactAccidents = new ArrayList<ImpactAccidentsDto>();

  private Integer year;

  private Long previousImpactId;

  private Long nextImpactId;
}
