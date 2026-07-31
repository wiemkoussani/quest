package com.africinvest.migration.partitions.bloc104;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.CashflowParametersConfiguration;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.CashflowParametersConfigurationRepository;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class V1_479_0__insertCashflowFields extends BaseJavaMigration {

    private static final String CASHFLOW_DIALOG_PREFIX = "CASHFLOW.CASHFLOW_DIALOG.";
    private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(
            CashflowFieldsRepository.class);
    private final InvestementCashflowTypeRepository investementCashflowTypeRepository = SpringUtility.getBean(
            InvestementCashflowTypeRepository.class);
    private final CashflowParametersConfigurationRepository cashflowParametersConfigurationRepository = SpringUtility.getBean(
            CashflowParametersConfigurationRepository.class);

    @Override
    @Transactional
    public void migrate(Context context) throws Exception {
        List<String> existingCashflowFieldsLabels = this.getExistingCashflowFieldsLabels();
        List<CashflowFields> createdCashflowFields = this.createCashflowFields();
        List<CashflowFields> cashflowFieldsToSave = this.filterNonExistingCashflowFields(createdCashflowFields, existingCashflowFieldsLabels);
        List<CashflowFields> savedCashFlowFields = this.saveCashflowFields(cashflowFieldsToSave);
        this.saveCashflowParametersConfiguration(savedCashFlowFields);


    }

    private List<CashflowFields> createCashflowFields() {
        List<CashflowFields> cashflowFields = new ArrayList<>();

        CashflowFields cashflowField = new CashflowFields("Total Value per Share Exit Committed", new Date(),
                CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_PER_SHARE_EXIT_COMMITTED", CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_PER_SHARE_EXIT_COMMITTED");
        cashflowFields.add(cashflowField);


        return cashflowFields;
    }

    private List<CashflowFields> saveCashflowFields(List<CashflowFields> cashflowFields) {
        return (List<CashflowFields>) cashflowFieldsRepository.saveAll(cashflowFields);
    }

    private void saveCashflowParametersConfiguration(List<CashflowFields> savedCashFlowFields) {
        List<CashflowParametersConfiguration> cashflowParametersConfigurations = new ArrayList<>();
        List<InvestementCashflowType> investementCashflowTypes = investementCashflowTypeRepository.findByActiveTrueOrderBySortRankAsc();
        savedCashFlowFields.forEach(field -> investementCashflowTypes.forEach(investementCashflowType -> cashflowParametersConfigurations.add(
                new CashflowParametersConfiguration(false, true, investementCashflowType, field))));
        cashflowParametersConfigurationRepository.saveAll(cashflowParametersConfigurations);
    }

    private List<String> getExistingCashflowFieldsLabels() {
        return cashflowFieldsRepository.findAllCashflowFieldLabels();
    }

    private List<CashflowFields> filterNonExistingCashflowFields(List<CashflowFields> createdCashflowFields, List<String> existingLabels) {
        return createdCashflowFields.stream()
                .filter(field -> !existingLabels.contains(field.getLabel()))
                .toList();
    }
}
