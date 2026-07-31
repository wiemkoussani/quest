package com.africinvest.erp.dto.mission;

import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class BudgetDto {
    private Long id;
    private String label;
    private Parameter category;
    private Double value;
    private String description;
    private Currency currency;
    public BudgetDto() {
    }

}
