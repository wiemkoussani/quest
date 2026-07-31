package com.africinvest.erp.dto.position;

import com.africinvest.erp.enumerations.Cashflow.PositionTypeEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class PositionModelDTO {

    private List<PositionFieldValueModelDTO> positionFieldValues= new ArrayList<>();

    public Map<String, Object> toCleanModelMap() {
        Map<String, Object> cleanMap = new LinkedHashMap<>();

        for (PositionFieldValueModelDTO fieldValue : positionFieldValues) {
            Map<String, Object> fieldMap = new LinkedHashMap<>();
            String label = fieldValue.getPositionField().getLabel();
            PositionTypeEnum positionType = fieldValue.getPositionField().getPositionType();

            if (positionType == PositionTypeEnum.AMOUNT && fieldValue.getAmountValue() != null) {
                Map<String, Object> amountMap = new LinkedHashMap<>();

                BigDecimal ic = fieldValue.getAmountValue().getAmountIC();
                if (ic != null ) {
                    amountMap.put("instrument Currency", ic);
                }
                if (!amountMap.isEmpty()) {
                    fieldMap.put("Amount Value", amountMap);
                }
            }

            else if (positionType == PositionTypeEnum.QUANTITY && fieldValue.getQuantityValue() != null) {
                Double q = fieldValue.getQuantityValue();
                fieldMap.put("Quantity Value", q);
            }

            // ---- RETURN ONLY NON-EMPTY FIELDS ----
            if (!fieldMap.isEmpty()) {
                cleanMap.put(label, fieldMap);
            }
        }

        return cleanMap;
    }


}
