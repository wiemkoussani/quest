package com.africinvest.migration.partitions.bloc102;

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

public class V1_471_0__insertCashflowFields extends BaseJavaMigration {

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

        CashflowFields cashflowField = new CashflowFields("Total Capital Gain or Loss on Shares Exited Due", new Date(),
                CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_DUE", CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_DUE");
        cashflowFields.add(cashflowField);
        cashflowField = new CashflowFields("Transaction Fee Due", new Date(), CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEE_DUE", CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEE_DUE");
        cashflowFields.add(cashflowField);

        cashflowField = new CashflowFields("Dividends Due", new Date(), CASHFLOW_DIALOG_PREFIX + "DIVIDENDS_DUE", CASHFLOW_DIALOG_PREFIX + "DIVIDENDS_DUE");
        cashflowFields.add(cashflowField);

        cashflowField = new CashflowFields("Board Allowance Fee Due", new Date(), CASHFLOW_DIALOG_PREFIX + "BOARD_ALLOWANCE_FEE_DUE", CASHFLOW_DIALOG_PREFIX + "BOARD_ALLOWANCE_FEE_DUE");
        cashflowFields.add(cashflowField);

        cashflowField = new CashflowFields("Total Capital Gain or Loss on Shares Exited Received", new Date(),
                CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_RECEIVED", CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_RECEIVED");
        cashflowFields.add(cashflowField);

        cashflowField = new CashflowFields("Transaction Fee Perceived", new Date(), CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEE_PERCEIVED", CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEE_PERCEIVED");
        cashflowFields.add(cashflowField);

        cashflowField = new CashflowFields("Dividends Perceived", new Date(), CASHFLOW_DIALOG_PREFIX + "DIVIDENDS_PERCEIVED", CASHFLOW_DIALOG_PREFIX + "DIVIDENDS_PERCEIVED");
        cashflowFields.add(cashflowField);

        cashflowField = new CashflowFields("Board Allowance Fee Perceived", new Date(), CASHFLOW_DIALOG_PREFIX + "BOARD_ALLOWANCE_FEE_PERCEIVED", CASHFLOW_DIALOG_PREFIX + "BOARD_ALLOWANCE_FEE_PERCEIVED");
        cashflowFields.add(cashflowField);

        cashflowField = new CashflowFields("Total capital gain or loss on shares exited committed transaction method"
                , new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_THE_TRANSACTION_BASED_METHOD",
                CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_THE_TRANSACTION_BASED_METHOD");
        cashflowFields.add(cashflowField);

        cashflowField = new CashflowFields("Total capital gain or loss on shares exited committed weighted average cost method",
                new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_THE_WEIGHTED_AVERAGE_COST_METHOD",
                CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_THE_WEIGHTED_AVERAGE_COST_METHOD");
        cashflowFields.add(cashflowField);

        cashflowField = new CashflowFields("Average Acquisition Value per Share Paid", new Date(),
                CASHFLOW_DIALOG_PREFIX + "AVERAGE_ACQUISITION_VALUE_PER_SHARE_PAID", CASHFLOW_DIALOG_PREFIX + "AVERAGE_ACQUISITION_VALUE_PER_SHARE_PAID");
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
