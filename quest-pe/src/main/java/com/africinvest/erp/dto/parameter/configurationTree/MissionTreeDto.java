package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
public class MissionTreeDto {
  private ArrayList<ParameterDto> transportReservationType;

  private ArrayList<ParameterDto> otherReservationType;

  private ArrayList<ParameterDto> timePreference;

  private ArrayList<ParameterDto> classPreference;
  private ArrayList<ParameterDto> budgetCategories;
  private ArrayList<ParameterDto> reservationStatus;
  private ArrayList<ParameterDto> paymentMethods;
}
