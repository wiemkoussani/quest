package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.FundStatusParameterDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundParametersDto {

  List<CurrencyDto> currency;

  List<ParameterDto> fundStatus;

  List<FundStatusParameterDto> fundStatusParameters;

  List<ParameterDto> fundType;

  List<ParameterDto> employmentRatio;

  List<ParameterDto> taxRatio;

  List<ParameterDto> offCatalogMaxEmploymentRatioParam;

  List<ParameterDto> freeMaxEmploymentRatioParam;

  List<ParameterDto> ocaMaxEmploymentRatioParam;

  List<ParameterDto> ocaCatalogMaxEmploymentRatioParam;

  List<ParameterDto> legalForm;

  List<RegionDto> regions = new ArrayList<RegionDto>();

  public FundParametersDto() {
    this.currency = new ArrayList<CurrencyDto>();
    this.fundStatus = new ArrayList<ParameterDto>();
    this.employmentRatio = new ArrayList<ParameterDto>();
    this.taxRatio = new ArrayList<ParameterDto>();
    this.offCatalogMaxEmploymentRatioParam = new ArrayList<ParameterDto>();
    this.freeMaxEmploymentRatioParam = new ArrayList<ParameterDto>();
    this.ocaMaxEmploymentRatioParam = new ArrayList<ParameterDto>();
    this.ocaCatalogMaxEmploymentRatioParam = new ArrayList<ParameterDto>();
    this.fundType = new ArrayList<ParameterDto>();
    this.legalForm = new ArrayList<ParameterDto>();
    this.regions = new ArrayList<RegionDto>();
    this.fundStatusParameters = new ArrayList<>();
  }

}
