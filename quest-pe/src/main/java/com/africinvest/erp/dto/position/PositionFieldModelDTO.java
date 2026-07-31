package com.africinvest.erp.dto.position;

import com.africinvest.erp.enumerations.Cashflow.PositionTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PositionFieldModelDTO {
    private String label;
    private PositionTypeEnum positionType;

}
