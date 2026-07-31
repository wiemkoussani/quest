package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangingStatusFieldsParameterDto {

  private List<SectorDto> sectors;

  private List<ParameterDto> sourceTypes;

  private List<CurrencyDto> currencies;

  private List<ParameterDto> eAndsCategories;

  private List<ParameterDto> legalForms;

  private List<ParameterDto> dealQualities;

  private List<ParameterDto> operationTypes;

  private List<OrderedParameterDto> hotDeal;

}
