package com.africinvest.erp.dto.position;

import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class PositionFieldValuesDto {
    private Long id;
    private PositionFieldsDto positionField;
    private Double quantityValue;
    private MultiCurrencyAmount amountValue;
}
