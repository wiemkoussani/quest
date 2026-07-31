package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.ActionDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.dto.investor.InvestorVehicleNameDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class FundRaisingGridDto {

  private List<ActionDto> actions;

  private String approach;

  private Double amount;

  private String fundRaisingName;

  private ParameterDto fundRaisingStatus;

  private FundNameDto fundName;

  private Double high;

  private Long id;

  private InvestorNameDto investor;

  private InvestorVehicleNameDto investorVehicle;

  private Double low;

  private OrderedParameterDto temperature;

  private List<AIUserDto> source;

  private Long permissionLevel = 0l;
}
