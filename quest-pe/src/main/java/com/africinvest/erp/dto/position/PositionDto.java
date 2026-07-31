package com.africinvest.erp.dto.position;

import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PositionDto {

  private Long id;

  private Long lastModification;

  private List<PositionFieldValuesDto> positionFieldValues= new ArrayList<>();

  private boolean instrumentsWithTheSameCurrency ;


  public PositionDto(boolean initializeFields) {
    if (initializeFields) {
      initializeNumericFields();
    }
  }

  private void initializeNumericFields() {
    Field[] fields = this.getClass().getDeclaredFields();
    for (Field field : fields) {
      if (!field.getName().equals("id")) {
        field.setAccessible(true);
        try {
          if (Number.class.isAssignableFrom(field.getType())) {
            if (field.getType() == Long.class) {
              field.set(this, 0L);
            } else if (field.getType() == Double.class) {
              field.set(this, 0.0);
            }
          } else if (field.getType() == double.class) {
            field.set(this, 0.0);
          } else if (field.getType() == long.class) {
            field.set(this, 0L);
          } else if (field.getType() == MultiCurrencyAmount.class) {
            Object multiCurrencyAmount = field.get(this);
            if (multiCurrencyAmount != null) {
              Field[] subfields = multiCurrencyAmount.getClass().getDeclaredFields();
              for (Field subfield : subfields) {
                subfield.setAccessible(true);
                if (subfield.getType() == BigDecimal.class) {
                  subfield.set(multiCurrencyAmount, BigDecimal.ZERO);
                }
              }
            }
          }
        } catch (IllegalAccessException e) {
          System.err.printf("Unable to initialize field: %s%n", field.getName());
        }
      }
    }
  }
}
