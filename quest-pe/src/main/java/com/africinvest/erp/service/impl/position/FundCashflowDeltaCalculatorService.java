package com.africinvest.erp.service.impl.position;

import com.africinvest.erp.domain.fund.MultiCurrencyAmount;

import com.africinvest.erp.dto.cashflow.CashflowFieldSingularValueDto;
import com.africinvest.erp.dto.cashflow.CashflowFieldsLiteDto;
import com.africinvest.erp.dto.fund.FundCashflowDto;

import java.util.HashMap;
import java.util.List;

import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
@AllArgsConstructor
public class FundCashflowDeltaCalculatorService {

    private final FieldValueHandlerService fieldValueHandlerService;


    public FundCashflowDto calculateDelta(FundCashflowDto dbCashflow, FundCashflowDto dtoCashflow) {
    if (dbCashflow == null || dtoCashflow == null) {
      throw new IllegalArgumentException("Both FundCashflow objects must not be null");
    }

      HashMap<String ,CashflowFieldsLiteDto> cashflowFieldsMap = new HashMap<>();
      dtoCashflow.getCashflowFieldValues().forEach(cashflowFieldValue -> {

      CashflowFieldsLiteDto field = cashflowFieldValue.getCashflowField();
      if(field.isActive()) {
          cashflowFieldsMap.put(field.getLabelKey(), field);
      }


      });

      HashMap<String ,Object> dbCashflowFieldValues=getCashflowFieldsValuesMap(dbCashflow);
      HashMap<String ,Object> dtoCashflowFieldValues=getCashflowFieldsValuesMap(dtoCashflow);
      HashMap<String ,Object> deltaCashflowFieldValue=new HashMap<>();

      dtoCashflowFieldValues.forEach((LabelKey,value) -> {
          CashflowFieldsLiteDto field = cashflowFieldsMap.get(LabelKey);
          if(CashflowFieldTypeEnum.NUMBER.equals(field.getFieldType()) || CashflowFieldTypeEnum.MULTICURRENCY.equals(field.getFieldType()))
          {
              Object deltavalue=fieldValueHandlerService.subtract(dtoCashflowFieldValues.get(LabelKey), dbCashflowFieldValues.get(LabelKey));
              deltaCashflowFieldValue.put(LabelKey,deltavalue);
          }


      });

        dtoCashflow.getCashflowFieldValues().forEach(cashflowFieldValue -> {
            CashflowFieldsLiteDto field = cashflowFieldValue.getCashflowField();
            List<CashflowFieldSingularValueDto> values = cashflowFieldValue.getValues();
            if (!values.isEmpty() && field.isActive()) {
                if (CashflowFieldTypeEnum.MULTICURRENCY.equals(field.getFieldType())) {
                    values.get(0).setAmountValue((MultiCurrencyAmount) deltaCashflowFieldValue.get(field.getLabelKey()));
                } else  if (CashflowFieldTypeEnum.NUMBER.equals(field.getFieldType())) {
                   values.get(0).setValue( String.valueOf(deltaCashflowFieldValue.get(field.getLabelKey())) );
                }
            }
        });
    return dtoCashflow;
  }

  private HashMap<String,Object> getCashflowFieldsValuesMap(FundCashflowDto cashflow)
  {
      HashMap<String ,Object> cashflowFieldValues = new HashMap<>();
      cashflow.getCashflowFieldValues().forEach(cashflowFieldValue -> {
          CashflowFieldsLiteDto field=cashflowFieldValue.getCashflowField();
          List<CashflowFieldSingularValueDto> values = cashflowFieldValue.getValues();
          if(!values.isEmpty() && field.isActive()) {
              if(CashflowFieldTypeEnum.MULTICURRENCY.equals(field.getFieldType()))
              {
                  cashflowFieldValues.put(field.getLabelKey(),values.get(0).getAmountValue());
              }
              else if(CashflowFieldTypeEnum.NUMBER.equals(field.getFieldType()))
              {
                  cashflowFieldValues.put(field.getLabelKey(),fieldValueHandlerService.parseNumber(values.get(0).getValue()));
              }
          }
      });
      return cashflowFieldValues;
  }


}

