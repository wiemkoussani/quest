package com.africinvest.erp.dto.positionFieldsConfig;

import com.africinvest.erp.domain.positionFieldsConfig.PositionFormulaEnum;
import com.africinvest.erp.domain.positionFieldsConfig.PositionLinkTypeEnum;
import com.africinvest.erp.dto.cashflow.CashflowFieldsDto;
import com.africinvest.erp.dto.position.PositionFieldsDto;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO linking a cashflow field to a position field, including the link type and formula.
 */
@Getter
@Setter
public class CashflowPositionFieldsLinkDto {

  private Long id;

  /** Cashflow field involved in the link. */
  private CashflowFieldsDto cashflowField;

  /** Position field involved in the link. */
  private PositionFieldsDto positionField;

  /** Type of link between cashflow and position fields. */
  private PositionLinkTypeEnum positionLinkTypeEnum;

  /** Formula used to calculate the position from the cashflow. */
  private PositionFormulaEnum positionFormulaEnum;
}
