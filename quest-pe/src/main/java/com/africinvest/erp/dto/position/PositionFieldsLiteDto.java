package com.africinvest.erp.dto.position;

import com.africinvest.erp.enumerations.Cashflow.PositionTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PositionFieldsLiteDto {
    private Long id;

    private String label;

    private String labelKey;

    private String visibilityKey;

    private boolean active;

    private int sortRank;

    private PositionTypeEnum positionType;
}
