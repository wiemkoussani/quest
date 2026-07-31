package com.africinvest.migration.partitions.bloc113;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class V1_512_0__changeCashflowFieldsLabels extends BaseJavaMigration {

    private final CashflowFieldsRepository cashflowFieldsRepository= SpringUtility.getBean( CashflowFieldsRepository.class);

    Map<String, String> labelMap = new HashMap<>() ;



    @Transactional
    @Override
    public void migrate(Context context) throws Exception {

        labelMap.put("Acquired quantity", "Quantity Subscribed");
        labelMap.put("Unit Price", "Nominal Value per Share");
        labelMap.put("Total Value Of Shares", "Total value of shares subscribed");
        labelMap.put("Disbursed Quantity", "Quantity of Shares Paid");
        labelMap.put("Amount Disbursed", "Total Value of Shares Paid");
        labelMap.put("Total Nominal Acquired", "Total Nominal Value of Shares Paid");

        List<CashflowFields> cashflowFieldsList = cashflowFieldsRepository.findAll();
        cashflowFieldsList.forEach(cashflowField -> {


            if(cashflowField.getLabel()!=null && labelMap.containsKey( cashflowField.getLabel() ))
            {
                String newLabel = labelMap.get( cashflowField.getLabel() );
                cashflowField.setLabel(newLabel);
            }


        });
        cashflowFieldsRepository.saveAll(cashflowFieldsList);

    }

}
