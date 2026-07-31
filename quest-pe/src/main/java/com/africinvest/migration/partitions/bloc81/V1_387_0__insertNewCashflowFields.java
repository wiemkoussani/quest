package com.africinvest.migration.partitions.bloc81;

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

public class V1_387_0__insertNewCashflowFields extends BaseJavaMigration {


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

    CashflowFields cashflowField = new CashflowFields("Date of disbursement", new Date(), CASHFLOW_DIALOG_PREFIX + "DATE_OF_DISBURSEMENT", CASHFLOW_DIALOG_PREFIX + "DATE_OF_DISBURSEMENT");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Invoice number", new Date(), CASHFLOW_DIALOG_PREFIX + "INVOICE_NUMBER", CASHFLOW_DIALOG_PREFIX + "INVOICE_NUMBER");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Invoice Date", new Date(), CASHFLOW_DIALOG_PREFIX + "INVOICE_DATE", CASHFLOW_DIALOG_PREFIX + "INVOICE_DATE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Due date", new Date(), CASHFLOW_DIALOG_PREFIX + "DUE_DATE", CASHFLOW_DIALOG_PREFIX + "DUE_DATE");
    cashflowFields.add(cashflowField);

    // Principal

    cashflowField = new CashflowFields("Principal invoiced", new Date(), CASHFLOW_DIALOG_PREFIX + "PRINCIPAL_INVOICED", CASHFLOW_DIALOG_PREFIX + "PRINCIPAL_INVOICED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Principal Paid", new Date(), CASHFLOW_DIALOG_PREFIX + "IS_PRINCIPAL_PAID", CASHFLOW_DIALOG_PREFIX + "IS_PRINCIPAL_PAID");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Principal Payment Date", new Date(), CASHFLOW_DIALOG_PREFIX + "PRINCIPAL_PAYMENT_DATE", CASHFLOW_DIALOG_PREFIX + "PRINCIPAL_PAYMENT_DATE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Principal Paid Amount", new Date(), CASHFLOW_DIALOG_PREFIX + "PRINCIPAL_PAID_AMOUNT", CASHFLOW_DIALOG_PREFIX + "PRINCIPAL_PAID_AMOUNT");
    cashflowFields.add(cashflowField);

    // Net Interests
    cashflowField = new CashflowFields("Net Interests invoiced", new Date(), CASHFLOW_DIALOG_PREFIX + "NET_INTERESTS_INVOICED", CASHFLOW_DIALOG_PREFIX + "NET_INTERESTS_INVOICED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Are Net Interests Paid", new Date(), CASHFLOW_DIALOG_PREFIX + "ARE_NET_INTERESTS_PAID", CASHFLOW_DIALOG_PREFIX + "ARE_NET_INTERESTS_PAID");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Net Interests Payment Date", new Date(), CASHFLOW_DIALOG_PREFIX + "NET_INTERESTS_PAYMENT_DATE", CASHFLOW_DIALOG_PREFIX + "NET_INTERESTS_PAYMENT_DATE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Net Interests Paid Amount", new Date(), CASHFLOW_DIALOG_PREFIX + "NET_INTERESTS_PAID_AMOUNT", CASHFLOW_DIALOG_PREFIX + "NET_INTERESTS_PAID_AMOUNT");
    cashflowFields.add(cashflowField);

    // Transaction Fees
    cashflowField = new CashflowFields("Transaction Fees invoiced", new Date(), CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEES_INVOICED", CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEES_INVOICED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Are Transaction Fees Paid", new Date(), CASHFLOW_DIALOG_PREFIX + "ARE_TRANSACTION_FEES_PAID", CASHFLOW_DIALOG_PREFIX + "ARE_TRANSACTION_FEES_PAID");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Transaction Fees Payment Date", new Date(), CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEES_PAYMENT_DATE", CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEES_PAYMENT_DATE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Transaction Fees Paid Amount", new Date(), CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEES_PAID_AMOUNT", CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEES_PAID_AMOUNT");
    cashflowFields.add(cashflowField);

    // Fixed Interests
    cashflowField = new CashflowFields("Fixed Interests invoiced", new Date(), CASHFLOW_DIALOG_PREFIX + "FIXED_INTERESTS_INVOICED", CASHFLOW_DIALOG_PREFIX + "FIXED_INTERESTS_INVOICED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Are Fixed Interests Paid", new Date(), CASHFLOW_DIALOG_PREFIX + "ARE_FIXED_INTERESTS_PAID", CASHFLOW_DIALOG_PREFIX + "ARE_FIXED_INTERESTS_PAID");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Fixed Interests Payment Date", new Date(), CASHFLOW_DIALOG_PREFIX + "FIXED_INTERESTS_PAYMENT_DATE", CASHFLOW_DIALOG_PREFIX + "FIXED_INTERESTS_PAYMENT_DATE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Fixed Interests Paid Amount", new Date(), CASHFLOW_DIALOG_PREFIX + "FIXED_INTERESTS_PAID_AMOUNT", CASHFLOW_DIALOG_PREFIX + "FIXED_INTERESTS_PAID_AMOUNT");
    cashflowFields.add(cashflowField);

    // Variable Interests
    cashflowField = new CashflowFields("Variable Interests invoiced", new Date(), CASHFLOW_DIALOG_PREFIX + "VARIABLE_INTERESTS_INVOICED", CASHFLOW_DIALOG_PREFIX + "VARIABLE_INTERESTS_INVOICED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Are Variable Interests Paid", new Date(), CASHFLOW_DIALOG_PREFIX + "ARE_VARIABLE_INTERESTS_PAID", CASHFLOW_DIALOG_PREFIX + "ARE_VARIABLE_INTERESTS_PAID");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Variable Interests Payment Date", new Date(), CASHFLOW_DIALOG_PREFIX + "VARIABLE_INTERESTS_PAYMENT_DATE", CASHFLOW_DIALOG_PREFIX + "VARIABLE_INTERESTS_PAYMENT_DATE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Variable Interests Paid Amount", new Date(), CASHFLOW_DIALOG_PREFIX + "VARIABLE_INTERESTS_PAID_AMOUNT", CASHFLOW_DIALOG_PREFIX + "VARIABLE_INTERESTS_PAID_AMOUNT");
    cashflowFields.add(cashflowField);

    // Late Interests
    cashflowField = new CashflowFields("Late Interests invoiced", new Date(), CASHFLOW_DIALOG_PREFIX + "LATE_INTERESTS_INVOICED", CASHFLOW_DIALOG_PREFIX + "LATE_INTERESTS_INVOICED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Are Late Interests Paid", new Date(), CASHFLOW_DIALOG_PREFIX + "ARE_LATE_INTERESTS_PAID", CASHFLOW_DIALOG_PREFIX + "ARE_LATE_INTERESTS_PAID");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Late Interests Payment Date", new Date(), CASHFLOW_DIALOG_PREFIX + "LATE_INTERESTS_PAYMENT_DATE", CASHFLOW_DIALOG_PREFIX + "LATE_INTERESTS_PAYMENT_DATE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Late Interests Paid Amount", new Date(), CASHFLOW_DIALOG_PREFIX + "LATE_INTERESTS_PAID_AMOUNT", CASHFLOW_DIALOG_PREFIX + "LATE_INTERESTS_PAID_AMOUNT");
    cashflowFields.add(cashflowField);

    // Withholding tax to deduct
    cashflowField = new CashflowFields("Withholding tax to deduct invoiced", new Date(), CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_INVOICED", CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_INVOICED");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Are Withholding tax to deduct Paid", new Date(), CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAID", CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAID");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Withholding tax to deduct Payment Date", new Date(), CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAYMENT_DATE", CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_DATE");
    cashflowFields.add(cashflowField);
    cashflowField = new CashflowFields("Withholding tax to deduct Paid Amount", new Date(), CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAID_AMOUNT", CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_AMOUNT");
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
