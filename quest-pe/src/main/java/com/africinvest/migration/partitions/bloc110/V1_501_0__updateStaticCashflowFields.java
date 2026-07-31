package com.africinvest.migration.partitions.bloc110;

import com.africinvest.erp.domain.parameter.CashflowFieldOption;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.List;

public class V1_501_0__updateStaticCashflowFields extends BaseJavaMigration {

    private final CashflowFieldsRepository  cashflowFieldsRepository= SpringUtility.getBean( CashflowFieldsRepository.class);

    List<String> staticCashflowFieldKeys = List.of(
           "CASHFLOW.AVG_COST_PER_SHARE",
            "CASHFLOW.AMOUNT_IN_LCY",
            "CASHFLOW_DIALOG.AMOUNT_INVESTED_BY_SPV",
            "CASHFLOW.AMOUNT_IN_LCY",
            "CASHFLOW.CASHFLOW_DIALOG.BALANCE_LOAN",
            "CASHFLOW.EXCHANGE_RATE",
            "CASHFLOW.EBITDA_MULTIPLE",
            "CASHFLOW.EXIT_TYPE",
            "CASHFLOW.NUMBER_SHARES",
            "CASHFLOW.NOMINAL_VALUE_IN_LCY",
            "CASHFLOW.CASHFLOW_DIALOG.NUMBER_OF_CB",
            "CASHFLOW.PRICE_PER_SHARE",
            "CASHFLOW.CASHFLOW_DIALOG.PRICE_PER_CB",
            "CASHFLOW.PRE_MONEY_EVALUATION",
            "CASHFLOW.POST_MONEY_EVALUATION",
            "CASHFLOW.CASHFLOW_DIALOG.PER",
            "CASHFLOW.PRICE_TO_BOOK",
            "CASHFLOW.REALIZED",
            "CASHFLOW.CASHFLOW_DIALOG.VALUATION_METHOD",
            "CASHFLOW.CASHFLOW_DIALOG.CURRENCY_CASHFLOW",
            "CASHFLOW.YEAR_OF_REFERENCE",
            "CASHFLOW.LOAN",
            "CASHFLOW.STAGE",
            "CASHFLOW.OPTION",
            "CASHFLOW.CASHFLOW_DIALOG.CALCULATION_METHOD"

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
