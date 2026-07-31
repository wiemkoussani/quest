package com.africinvest.erp.dto.position;

import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.dto.positionFieldsConfig.CashflowPositionFieldsLinkLiteDto;
import com.africinvest.erp.enumerations.Cashflow.PositionTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PositionFieldsDto {

  private Long id;

  private String label;

  private String labelKey;

  private String visibilityKey;

  private boolean active;

  private int sortRank;

  private PositionTypeEnum positionType;

  private List<CashflowPositionFieldsLinkLiteDto> positionLinks = new ArrayList<>();


}
