package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.workflow.StatusDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealShortcutDto {

  private Long id;

  private InvestmentEntityDto firstInvestmentEntity;
  private List<InvestmentEntityDto> coInvestmentEntities;

  private StatusDto dealStatus;

  private ParameterDto subStatus;

  private ParameterDto africinvestSector;

  private LocationDto country;

  private OrderedParameterDto hotDeal;

  private String screeningMemoLink;

  private ParameterDto investmentTypeEkuity;

  private List<GICSDto> sectors;

  private LocationDto governorate;

  private LocationDto delegation;

  public DealShortcutDto() {
  }
}
