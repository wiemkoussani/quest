package com.africinvest.migration.partitions.bloc109;

import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.domain.fund.CashflowFieldValues;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.lang.reflect.Field;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class V1_497_0__addCashflowFieldsFormula extends BaseJavaMigration {

    private  final CashflowFieldsRepository cashflowFieldsRepository= SpringUtility.getBean(CashflowFieldsRepository.class);
    private final Map<String, String> formulas = new HashMap<>();


    @Transactional
    @Override
    public void migrate(Context context) throws Exception {

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.PRICE_PER_CB",
                "CASHFLOW.AMOUNT_IN_LCY / CASHFLOW.CASHFLOW_DIALOG.NUMBER_OF_CB");

        formulas.put("CASHFLOW.PRICE_PER_SHARE",
                "CASHFLOW.AMOUNT_IN_LCY / CASHFLOW.NUMBER_SHARES");

        formulas.put("CASHFLOW.EXCHANGE_RATE",
                "CASHFLOW.AMOUNT_IN_LCY / CASHFLOW.AMOUNT_IN_FCY");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_NOMINAL_ACQUIRED",
                "CASHFLOW.CASHFLOW_DIALOG.DISBURSED_QUANTITY * CASHFLOW.CASHFLOW_DIALOG.UNIT_PRICE");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.AMOUNT_DISBURSED",
                "CASHFLOW.CASHFLOW_DIALOG.DISBURSED_QUANTITY * CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_OF_SHARES",
                "CASHFLOW.CASHFLOW_DIALOG.ACQUIRED_QUANTITY * CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_OF_SHARES_EXITED_COMMITED",
                "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_COMMITTED * CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXIT_COMMITTED");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_OF_SHARES_EXITED_PERCEIVED",
                "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED * CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXITED");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_NOMINAL_VALUE_OF_SHARES_EXITED_PERCEIVED",
                "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED * CASHFLOW.CASHFLOW_DIALOG.UNIT_PRICE");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_PREMIUM_VALUE_OF_SHARES_EXITED_PERCEIVED",
                "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED * (CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE - CASHFLOW.CASHFLOW_DIALOG.UNIT_PRICE)");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_CAPITAL_GAIN_OR_LOSS_BASED_ON_TRANSACTION_BASED_METHOD",
                "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED * (CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXITED - CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE)");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_THE_TRANSACTION_BASED_METHOD",
                "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_COMMITTED * (CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXIT_COMMITTED - CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE)");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_CAPITAL_GAIN_OR_LOSS_BASED_ON_WEIGHTED_AVERAGE_COST_METHOD",
                "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED * (CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXITED - CASHFLOW.CASHFLOW_DIALOG.AVERAGE_ACQUISITION_VALUE_PER_SHARE_PAID)");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_THE_WEIGHTED_AVERAGE_COST_METHOD",
                "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_COMMITTED * (CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXIT_COMMITTED - CASHFLOW.CASHFLOW_DIALOG.AVERAGE_ACQUISITION_VALUE_PER_SHARE_PAID)");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_AMOUNT_SOLD",
                "CASHFLOW.CASHFLOW_DIALOG.TOTAL_QUANTITY_SOLD * CASHFLOW.CASHFLOW_DIALOG.UNIT_TRANSFER_COSTS");

        formulas.put("CASHFLOW.CASHFLOW_DIALOG.TOTAL_ACQUISITION_FEES",
                "CASHFLOW.CASHFLOW_DIALOG.AMOUNT_DISBURSED - CASHFLOW.CASHFLOW_DIALOG.TOTAL_NOMINAL_ACQUIRED");

        List<CashflowFields> cashflowsFieldsList = cashflowFieldsRepository.findAll();
        List<CashflowFields> cashflowsFieldsListToSave= new ArrayList<>();
        Map<String, CashflowFields> cashflowFieldsMap = new HashMap<>();
        cashflowsFieldsList.forEach(field -> {
            cashflowFieldsMap.put(field.getLabelKey(), field);
        });

        formulas.forEach((key, formula) -> {

            CashflowFields field = cashflowFieldsMap.get(key);
            field.setFormula(formula);
            cashflowsFieldsListToSave.add(field);

            List<String> formulaKeys= extractKeysFromFormula(formula);
            formulaKeys.forEach((formulaKey) -> {
                CashflowFields formulafield = cashflowFieldsMap.get(formulaKey);
                if(formulafield.getDependents().stream().noneMatch(dependent -> dependent.getLabelKey().equals(field.getLabelKey())))
                {
                    formulafield.getDependents().add(field);
                    cashflowsFieldsListToSave.add(formulafield);
                }

            });

        });
        cashflowFieldsRepository.saveAll(cashflowsFieldsListToSave);

    }

    public  List<String> extractKeysFromFormula(String formula) {
        List<String> variables = new ArrayList<>();


        Pattern pattern = Pattern.compile("[A-Za-z_][A-Za-z0-9_.]*");
        Matcher matcher = pattern.matcher(formula);

        while (matcher.find()) {
            String variable = matcher.group();
                variables.add(variable);
        }

        return variables;
    }
}
