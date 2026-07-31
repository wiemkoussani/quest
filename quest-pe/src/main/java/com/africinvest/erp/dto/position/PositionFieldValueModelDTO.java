package com.africinvest.erp.dto.position;

import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PositionFieldValueModelDTO {
    private PositionFieldModelDTO positionField;
    private Double quantityValue;
    private MultiCurrencyAmount amountValue;
}
