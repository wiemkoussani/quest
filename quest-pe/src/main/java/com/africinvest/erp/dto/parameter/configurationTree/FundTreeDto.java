package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FundTreeDto {

  private ArrayList<ParameterDto> fundType;

  private ArrayList<ParameterDto> employmentRatio;

  private ArrayList<ParameterDto> taxRatio;

  private ArrayList<ParameterDto> offCatalogMaxEmploymentRatio;

  private ArrayList<ParameterDto> freeMaxEmploymentRatio;

  private ArrayList<ParameterDto> ocaMaxEmploymentRatio;

  private ArrayList<ParameterDto> ocaCatalogMaxEmploymentRatio;


  private ArrayList<ParameterDto> legalForm;

  private ArrayList<ParameterDto> closingType;

  private ArrayList<ParameterDto> fundRaisingStatus;

  private ArrayList<ParameterDto> valuationMethod;

  private ArrayList<ParameterDto> eventType;

  private ArrayList<ParameterDto> fundMeetingType;
}
