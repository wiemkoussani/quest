package com.africinvest.migration.partitions.bloc110;


import com.africinvest.erp.domain.parameter.CashflowFieldOption;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.CurrencyRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

public class V1_500_0__addOptionsInDropdownCashflowFieldsFromCurrency extends BaseJavaMigration {


    private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(
            CashflowFieldsRepository.class);
    private final CurrencyRepository currencyRepository = SpringUtility.getBean(
            CurrencyRepository.class);


    @Override
    @Transactional
    public void migrate(Context context) throws Exception {

        String currencyCashflowLabel = "Currency";
        Optional<CashflowFields> cashflowFields= cashflowFieldsRepository.findByLabelAndActiveTrue(currencyCashflowLabel);
        if(cashflowFields.isPresent()) {
            CashflowFields cashflowField=cashflowFields.get();
            cashflowField.setLabelKey("CASHFLOW.CASHFLOW_DIALOG.CURRENCY_CASHFLOW");
            cashflowField.setFieldType(CashflowFieldTypeEnum.SEARCH);

            HashMap<String,Boolean> alreadyExitOptionNames = new HashMap<>();
            if(cashflowField.getOptions()!=null) {
                cashflowField.getOptions().forEach(option -> {alreadyExitOptionNames.put(option.getOptionName(),  true);});
            }


            List<Currency> currencyList=currencyRepository.findByActiveTrueOrderBySortRankAsc();
            if(currencyList!=null && !currencyList.isEmpty()) {
                currencyList.forEach((currency)->{

                    CashflowFieldOption option=new CashflowFieldOption();
                    option.setDefaultValue(currency.isDefaultCurrency());
                    option.setOptionName(currency.getName());
                    option.setFrenchOptionName(currency.getName());
                    option.setOptionOrder(currency.getSortRank());

                    if(alreadyExitOptionNames.get(currency.getName())==null || !alreadyExitOptionNames.get(currency.getName())) {
                        cashflowField.getOptions().add(option);
                    }
                });

            }
            cashflowFieldsRepository.save(cashflowField);


        }

    }
}
