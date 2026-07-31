package com.africinvest.migration.partitions.bloc112;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.List;

public class V1_510_0__updateStaticCashflowFields extends BaseJavaMigration {

    private final CashflowFieldsRepository  cashflowFieldsRepository= SpringUtility.getBean( CashflowFieldsRepository.class);

    List<String> staticCashflowFieldKeys = List.of(
            "CASHFLOW.AMOUNT_IN_FCY"

            );


    @Transactional
    @Override
    public void migrate(Context context) throws Exception {

        List<CashflowFields> cashflowFieldsList = cashflowFieldsRepository.findAll();
        cashflowFieldsList.forEach(cashflowField -> {


            if(cashflowField.getLabelKey()!=null && staticCashflowFieldKeys.contains(cashflowField.getLabelKey()))
            {
                cashflowField.setStaticField(true);
            }


        });
        cashflowFieldsRepository.saveAll(cashflowFieldsList);

    }


}
