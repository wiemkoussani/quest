package com.africinvest.migration.partitions.bloc121;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class V1_544_0__addPrincipalCashflowFields extends BaseJavaMigration {

    private final CashflowFieldsRepository  cashflowFieldsRepository= SpringUtility.getBean( CashflowFieldsRepository.class);

    Map<String, String> principalCashflowFields = Map.ofEntries(
            Map.entry("CASHFLOW.CASHFLOW_DIALOG.FUND", "Fund"),
            Map.entry("CASHFLOW.CASHFLOW_DIALOG.COMPANY", "Company"),
            Map.entry("CASHFLOW.CASHFLOW_DIALOG.SUBFUND", "Subfund"),
            Map.entry("CASHFLOW.CASHFLOW_DIALOG.COMMITTEE", "Committee"),
            Map.entry("CASHFLOW.CASHFLOW_DIALOG.SECTOR", "Sector"),
            Map.entry("CASHFLOW.CASHFLOW_DIALOG.INSTRUMENT", "Instrument"),
            Map.entry("CASHFLOW.CASHFLOW_DIALOG.INVESTMENT_SCOPE", "Investment Scope"),
            Map.entry("CASHFLOW.CASHFLOW_DIALOG.TRANSACTION_NATURE", "Transaction Nature"),
            Map.entry("CASHFLOW.CASHFLOW_DIALOG.DATE", "Date"),
            Map.entry("CASHFLOW.CASHFLOW_DIALOG.DESCRIPTION", "Description")
    );


    @Transactional
    @Override
    public void migrate(Context context) throws Exception {
        List<CashflowFields> cashflowFieldsToBeSaved=new ArrayList<>();
        List<CashflowFields> cashflowFieldsList = cashflowFieldsRepository.findAll();
        Set<String> cashflowFieldsKeys = cashflowFieldsList.stream().
                map(CashflowFields::getLabelKey).collect(Collectors.toSet());

        principalCashflowFields.forEach((key, label)  -> {


            if(!cashflowFieldsKeys.contains(key))
            {
                CashflowFields cashflowField =new CashflowFields();
                cashflowField.setLabelKey(key);
                cashflowField.setLabel(label);
                cashflowField.setPrincipalField(true);
                if("CASHFLOW.CASHFLOW_DIALOG.DATE".equals(key))
                {
                    cashflowField.setFieldType(CashflowFieldTypeEnum.DATE);
                }
                else if("CASHFLOW.CASHFLOW_DIALOG.DESCRIPTION".equals(key))
                {
                    cashflowField.setFieldType(CashflowFieldTypeEnum.TEXT);
                }
                else
                {
                    cashflowField.setFieldType(CashflowFieldTypeEnum.SEARCH);
                }
                cashflowFieldsToBeSaved.add(cashflowField);
            }


        });
        cashflowFieldsRepository.saveAll(cashflowFieldsToBeSaved);

    }


}
