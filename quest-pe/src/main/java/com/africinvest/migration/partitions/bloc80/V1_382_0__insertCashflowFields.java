package com.africinvest.migration.partitions.bloc80;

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

public class V1_382_0__insertCashflowFields extends BaseJavaMigration {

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

    CashflowFields cashflowField = new CashflowFields("Soft Amount Committed", new Date(), CASHFLOW_DIALOG_PREFIX + "SOFT_AMOUNT_COMMITTED", CASHFLOW_DIALOG_PREFIX + "SOFT_AMOUNT_COMMITTED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Capital call Number", new Date(), CASHFLOW_DIALOG_PREFIX + "CAPITAL_CALL_NUMBER", CASHFLOW_DIALOG_PREFIX + "CAPITAL_CALL_NUMBER");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Due Date Capital Call", new Date(), CASHFLOW_DIALOG_PREFIX + "DUE_DATE_CAPITAL_CALL", CASHFLOW_DIALOG_PREFIX + "DUE_DATE_CAPITAL_CALL");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Amount Called IC", new Date(), CASHFLOW_DIALOG_PREFIX + "AMOUNT_CALLED", CASHFLOW_DIALOG_PREFIX + "AMOUNT_CALLED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Hard Amount Committed", new Date(), CASHFLOW_DIALOG_PREFIX + "HARD_AMOUNT_COMMITTED", CASHFLOW_DIALOG_PREFIX + "HARD_AMOUNT_COMMITTED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Acquired quantity", new Date(), CASHFLOW_DIALOG_PREFIX + "ACQUIRED_QUANTITY", CASHFLOW_DIALOG_PREFIX + "ACQUIRED_QUANTITY");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Unit Price", new Date(), CASHFLOW_DIALOG_PREFIX + "UNIT_PRICE", CASHFLOW_DIALOG_PREFIX + "UNIT_PRICE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Issuance Premium Per Share", new Date(), CASHFLOW_DIALOG_PREFIX + "ISSUANCE_PREMIUM_PER_SHARE", CASHFLOW_DIALOG_PREFIX + "ISSUANCE_PREMIUM_PER_SHARE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Total Nominal Acquired Ic", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_NOMINAL_ACQUIRED", CASHFLOW_DIALOG_PREFIX + "TOTAL_NOMINAL_ACQUIRED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Total Acquisition Fees Ic", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_ACQUISITION_FEES", CASHFLOW_DIALOG_PREFIX + "TOTAL_ACQUISITION_FEES");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Amount Disbursed Ic", new Date(), CASHFLOW_DIALOG_PREFIX + "AMOUNT_DISBURSED", CASHFLOW_DIALOG_PREFIX + "AMOUNT_DISBURSED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Disbursed Quantity", new Date(), CASHFLOW_DIALOG_PREFIX + "DISBURSED_QUANTITY", CASHFLOW_DIALOG_PREFIX + "DISBURSED_QUANTITY");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Valuation Date", new Date(), CASHFLOW_DIALOG_PREFIX + "VALUATION_DATE", CASHFLOW_DIALOG_PREFIX + "VALUATION_DATE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Workings", new Date(), CASHFLOW_DIALOG_PREFIX + "WORKINGS", CASHFLOW_DIALOG_PREFIX + "WORKINGS");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Valuation Ic", new Date(), CASHFLOW_DIALOG_PREFIX + "VALUATION", CASHFLOW_DIALOG_PREFIX + "VALUATION");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Total Quantity Sold", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_QUANTITY_SOLD", CASHFLOW_DIALOG_PREFIX + "TOTAL_QUANTITY_SOLD");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Unit Price Of Sale", new Date(), CASHFLOW_DIALOG_PREFIX + "UNIT_PRICE_OF_SALE", CASHFLOW_DIALOG_PREFIX + "UNIT_PRICE_OF_SALE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Unit Transfer Costs", new Date(), CASHFLOW_DIALOG_PREFIX + "UNIT_TRANSFER_COSTS", CASHFLOW_DIALOG_PREFIX + "UNIT_TRANSFER_COSTS");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Total Amount Sold Ic", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_AMOUNT_SOLD", CASHFLOW_DIALOG_PREFIX + "TOTAL_AMOUNT_SOLD");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Total Transfer Costs Ic", new Date(), CASHFLOW_DIALOG_PREFIX + "TOTAL_TRANSFER_COSTS", CASHFLOW_DIALOG_PREFIX + "TOTAL_TRANSFER_COSTS");
    cashflowFields.add(cashflowField);
    return cashflowFields;
  }

  private List<CashflowFields> saveCashflowFields(List<CashflowFields> cashflowFields) {
    return (List<CashflowFields>) cashflowFieldsRepository.saveAll(cashflowFields);
  }

  private void saveCashflowParametersConfiguration(List<CashflowFields> savedCashFlowFields) {
    List<CashflowParametersConfiguration> cashflowParametersConfigurations = new ArrayList<>();
    List<InvestementCashflowType> investementCashflowTypes = investementCashflowTypeRepository.findByActiveTrueOrderBySortRankAsc();
    savedCashFlowFields.forEach(field -> investementCashflowTypes.forEach(investementCashflowType -> cashflowParametersConfigurations.add(new CashflowParametersConfiguration(false, true, investementCashflowType, field))));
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
