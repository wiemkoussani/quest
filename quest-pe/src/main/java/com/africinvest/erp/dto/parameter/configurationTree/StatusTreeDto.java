package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.FundStatusParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class StatusTreeDto {

  private ArrayList<ParameterDto> contactStatus;

  private ArrayList<ParameterDto> companyStatus;

  private ArrayList<ParameterDto> dealStatus;

  private ArrayList<ParameterDto> fundStatus;

  private ArrayList<ParameterDto> investorStatus;

  private List<FundStatusParameterDto> fundStatusParameters = new ArrayList<>();
}
