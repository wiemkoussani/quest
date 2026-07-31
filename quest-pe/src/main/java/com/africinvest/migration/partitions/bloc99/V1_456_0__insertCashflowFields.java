package com.africinvest.migration.partitions.bloc99;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.CashflowParametersConfiguration;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.CashflowParametersConfigurationRepository;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_456_0__insertCashflowFields extends BaseJavaMigration {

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

    CashflowFields cashflowField = new CashflowFields("Total Value Of Shares", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_OF_SHARES",
        CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_OF_SHARES");
    cashflowFields.add(cashflowField);
     cashflowField = new CashflowFields("Total Value per Share", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_PER_SHARE", CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_PER_SHARE");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Share number", new Date(), CASHFLOW_DIALOG_PREFIX + "SHARE_NUMBER", CASHFLOW_DIALOG_PREFIX + "SHARE_NUMBER");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Calculation method", new Date(), CASHFLOW_DIALOG_PREFIX + "CALCULATION_METHOD", CASHFLOW_DIALOG_PREFIX + "CALCULATION_METHOD");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Quantity of Shares Exited Committed", new Date(), CASHFLOW_DIALOG_PREFIX + "QUANTITY_OF_SHARES_EXITED_COMMITTED", CASHFLOW_DIALOG_PREFIX + "QUANTITY_OF_SHARES_EXITED_COMMITTED");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Total Value per Share Exited", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_PER_SHARE_EXITED", CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_PER_SHARE_EXITED");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Total Value of Shares Exited Committed", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_OF_SHARES_EXITED_COMMITED", CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_OF_SHARES_EXITED_COMMITED");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Quantity of Shares Exited Perceived", new Date(), CASHFLOW_DIALOG_PREFIX + "QUANTITY_OF_SHARES_EXITED_PERCEIVED", CASHFLOW_DIALOG_PREFIX + "QUANTITY_OF_SHARES_EXITED_PERCEIVED");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Total Value of Shares Exited Perceived", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_OF_SHARES_EXITED_PERCEIVED", CASHFLOW_DIALOG_PREFIX + "TOTAL_VALUE_OF_SHARES_EXITED_PERCEIVED");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Total Nominal Value of Shares Exited Perceived", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_NOMINAL_VALUE_OF_SHARES_EXITED_PERCEIVED", CASHFLOW_DIALOG_PREFIX + "TOTAL_NOMINAL_VALUE_OF_SHARES_EXITED_PERCEIVED");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Total Premium Value of Shares Exited Perceived", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_PREMIUM_VALUE_OF_SHARES_EXITED_PERCEIVED", CASHFLOW_DIALOG_PREFIX + "TOTAL_PREMIUM_VALUE_OF_SHARES_EXITED_PERCEIVED");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Total Capital Gain or Loss Based on the Transaction Based Method", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_BASED_ON_TRANSACTION_BASED_METHOD", CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_BASED_ON_TRANSACTION_BASED_METHOD");
    cashflowFields.add(cashflowField);

    cashflowField = new CashflowFields("Total Capital Gain or Loss Based on the Weighted Average Cost Method", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_BASED_ON_WEIGHTED_AVERAGE_COST_METHOD", CASHFLOW_DIALOG_PREFIX + "TOTAL_CAPITAL_GAIN_OR_LOSS_BASED_ON_WEIGHTED_AVERAGE_COST_METHOD");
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
