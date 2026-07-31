package com.africinvest.erp.dto.positionFieldsConfig;

import com.africinvest.erp.domain.positionFieldsConfig.PositionFormulaEnum;
import com.africinvest.erp.domain.positionFieldsConfig.PositionLinkTypeEnum;
import com.africinvest.erp.dto.cashflow.CashflowFieldsDto;
import com.africinvest.erp.dto.cashflow.CashflowFieldsLiteDto;
import com.africinvest.erp.dto.position.PositionFieldsLiteDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CashflowPositionFieldsLinkLiteDto {
    private Long id;

    /** Cashflow field involved in the link. */
    private CashflowFieldsLiteDto cashflowField;

    /** Position field involved in the link. */
    private PositionFieldsLiteDto positionField;

    /** Type of link between cashflow and position fields. */
    private PositionLinkTypeEnum positionLinkTypeEnum;

    /** Formula used to calculate the position from the cashflow. */
    private PositionFormulaEnum positionFormulaEnum;
}
