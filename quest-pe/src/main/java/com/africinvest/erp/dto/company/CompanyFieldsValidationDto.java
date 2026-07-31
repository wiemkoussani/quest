package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyFieldsValidationDto {

  private Long id;

  private List<GICSParticipationDto> sectors;

  private ParameterDto eAndgCategory;

  private CurrencyDto currency;

  private Integer asOfYear;

  private Double turnover;

  private ParameterDto legalForm;

  private AfricinvestEntityDto auditors;

  private String website;
}
