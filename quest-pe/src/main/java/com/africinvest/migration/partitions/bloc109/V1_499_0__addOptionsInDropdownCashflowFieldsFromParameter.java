package com.africinvest.migration.partitions.bloc109;


import com.africinvest.erp.domain.parameter.CashflowFieldOption;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

public class V1_499_0__addOptionsInDropdownCashflowFieldsFromParameter extends BaseJavaMigration {


    private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(
            CashflowFieldsRepository.class);
    private final ParameterRepository parameterRepository = SpringUtility.getBean(
            ParameterRepository.class);


    @Override
    @Transactional
    public void migrate(Context context) throws Exception {

        Map<ParameterTypeEnum, String> parameterTypeToCashflowFieldKey = Map.of(
                ParameterTypeEnum.EXIT_TYPE, "CASHFLOW.EXIT_TYPE",
                ParameterTypeEnum.CASHFLOW_STAGE, "CASHFLOW.STAGE",
                ParameterTypeEnum.VALUATION_METHOD, "CASHFLOW.CASHFLOW_DIALOG.VALUATION_METHOD",
                ParameterTypeEnum.OPTIONS_CASHFLOW, "CASHFLOW.OPTION"
        );

        checkexistenceofOptionCashflowField();

        Map<String, Set<String>> cashflowFieldOptionNames=new HashMap<>();
        Map<String, List<CashflowFieldOption>> cashflowFieldOptions=new HashMap<>();

        List<String> cashflowFieldsKeys= parameterTypeToCashflowFieldKey.values().stream().toList();
        List<CashflowFields> cashflowFields= cashflowFieldsRepository.findByLabelKeyIsInAndActiveTrue(cashflowFieldsKeys);

        cashflowFields.forEach(field->{
            cashflowFieldOptions.put(field.getLabelKey(),new ArrayList<>());
            cashflowFieldOptionNames.put(field.getLabelKey(),new HashSet<>());
            field.getOptions().forEach(option->{cashflowFieldOptionNames.get(field.getLabelKey()).add(option.getOptionName());});
        });

        List<ParameterTypeEnum> parameterTypes = parameterTypeToCashflowFieldKey.keySet().stream().toList();
        List<Parameter> parameterList=parameterRepository.findByTypeInAndActiveTrueOrderBySortRankAsc(parameterTypes);

        parameterList.forEach(parameter->{
            CashflowFieldOption option =new CashflowFieldOption();
            option.setOptionName(parameter.getValue());
            option.setFrenchOptionName(parameter.getValue());
            option.setOptionOrder(parameter.getSortRank());
            option.setDefaultValue(parameter.isDefaultValue());

            String cashflowFieldKey = parameterTypeToCashflowFieldKey.get(parameter.getType());
            if(!cashflowFieldOptionNames.get(cashflowFieldKey).contains(option.getOptionName())) {
                cashflowFieldOptions.get(cashflowFieldKey).add(option);
            }
        });
        cashflowFields.forEach(field->{

            field.getOptions().addAll(cashflowFieldOptions.get(field.getLabelKey()));
        });


        cashflowFieldsRepository.saveAll(cashflowFields);

    }

    private void checkexistenceofOptionCashflowField()
    {
        Optional<CashflowFields> cashflowFields= cashflowFieldsRepository.findByLabelKeyAndActiveTrue("CASHFLOW.OPTION");
        if(cashflowFields.isEmpty())
        {
            CashflowFields cashflowField=new CashflowFields();
            cashflowField.setLabelKey("CASHFLOW.OPTION");
            cashflowField.setLabel("options");
            cashflowField.setActive(true);
            cashflowField.setFieldType(CashflowFieldTypeEnum.SEARCH);
            cashflowField.setOptions(new HashSet<>());
            cashflowFieldsRepository.save(cashflowField);
        }
    }
}
