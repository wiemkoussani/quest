package com.africinvest.migration.partitions.bloc82;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_389_0__updateCashflowFieldsLabelKeyAndVisibilityKey extends BaseJavaMigration {

  private static final String CASHFLOW_DIALOG_PREFIX = "CASHFLOW.CASHFLOW_DIALOG.";

  private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(
      CashflowFieldsRepository.class);

  private void updateWithHoldingCashflowField() {
    CashflowFields withholdingCashflowFields = cashflowFieldsRepository.findByLabelAndLabelKey("Withholding tax to deduct Paid Amount", CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAID_AMOUNT");
    if (withholdingCashflowFields != null) {
      withholdingCashflowFields.setLabelKey(CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAID");
      withholdingCashflowFields.setVisibilityKey(CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAID");
    }
    CashflowFields withholdinPaymentDateCashflowFields = cashflowFieldsRepository.findByLabelAndLabelKey("Withholding tax to deduct Payment Date", CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAYMENT_DATE");
    if (withholdinPaymentDateCashflowFields != null) {
      withholdinPaymentDateCashflowFields.setLabelKey(CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAYMENT_DATE");
      withholdinPaymentDateCashflowFields.setVisibilityKey(CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAYMENT_DATE");
    }
    CashflowFields areWithholdingPaidCashflowFields = cashflowFieldsRepository.findByLabelAndLabelKey("Are Withholding tax to deduct Paid", CASHFLOW_DIALOG_PREFIX + "WITHHOLDING_TAX_TO_DEDUCT_PAID");
    if (areWithholdingPaidCashflowFields != null) {
      areWithholdingPaidCashflowFields.setLabelKey(CASHFLOW_DIALOG_PREFIX + "ARE_WITHHOLDING_TAX_TO_DEDUCT_PAID");
      areWithholdingPaidCashflowFields.setVisibilityKey(CASHFLOW_DIALOG_PREFIX + "ARE_WITHHOLDING_TAX_TO_DEDUCT_PAID");
    }
  }

  @Override
  public void migrate(Context context) throws Exception {
    this.updateWithHoldingCashflowField();
    this.updatePrincipalPaidField();
    this.updateNetInterestsPaidField();
    this.updateTransactionFeesPaidField();
    this.updateFixedInterestsPaidField();
    this.updateVariableInterestsPaidField();
    this.updateLateInterestsPaidField();

  }

  private void updatePrincipalPaidField() {
    CashflowFields withholdingCashflowFields = cashflowFieldsRepository.findByLabelAndLabelKey("Principal Paid Amount", CASHFLOW_DIALOG_PREFIX + "PRINCIPAL_PAID_AMOUNT");
    if (withholdingCashflowFields != null) {
      withholdingCashflowFields.setLabelKey(CASHFLOW_DIALOG_PREFIX + "PRINCIPAL_PAID");
      withholdingCashflowFields.setVisibilityKey(CASHFLOW_DIALOG_PREFIX + "PRINCIPAL_PAID");
    }
  }

  private void updateNetInterestsPaidField() {
    CashflowFields netInterestsPaidAmountCashflowFields = cashflowFieldsRepository.findByLabelAndLabelKey("Net Interests Paid Amount", CASHFLOW_DIALOG_PREFIX + "NET_INTERESTS_PAID_AMOUNT");
    if (netInterestsPaidAmountCashflowFields != null) {
      netInterestsPaidAmountCashflowFields.setLabelKey(CASHFLOW_DIALOG_PREFIX + "NET_INTERESTS_PAID");
      netInterestsPaidAmountCashflowFields.setVisibilityKey(CASHFLOW_DIALOG_PREFIX + "NET_INTERESTS_PAID");
    }
  }

  private void updateTransactionFeesPaidField() {
    CashflowFields transactionFeesPaidAmountCashflowFields = cashflowFieldsRepository.findByLabelAndLabelKey("Transaction Fees Paid Amount", CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEES_PAID_AMOUNT");
    if (transactionFeesPaidAmountCashflowFields != null) {
      transactionFeesPaidAmountCashflowFields.setLabelKey(CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEES_PAID");
      transactionFeesPaidAmountCashflowFields.setVisibilityKey(CASHFLOW_DIALOG_PREFIX + "TRANSACTION_FEES_PAID");
    }
  }

  private void updateFixedInterestsPaidField() {
    CashflowFields fixedInterestsPaidAmountCashflowFields = cashflowFieldsRepository.findByLabelAndLabelKey("Fixed Interests Paid Amount", CASHFLOW_DIALOG_PREFIX + "FIXED_INTERESTS_PAID_AMOUNT");
    if (fixedInterestsPaidAmountCashflowFields != null) {
      fixedInterestsPaidAmountCashflowFields.setLabelKey(CASHFLOW_DIALOG_PREFIX + "FIXED_INTERESTS_PAID");
      fixedInterestsPaidAmountCashflowFields.setVisibilityKey(CASHFLOW_DIALOG_PREFIX + "FIXED_INTERESTS_PAID");
    }
  }

  private void updateVariableInterestsPaidField() {
    CashflowFields variableInterestsPaidAmountCashflowFields = cashflowFieldsRepository.findByLabelAndLabelKey("Variable Interests Paid Amount", CASHFLOW_DIALOG_PREFIX + "VARIABLE_INTERESTS_PAID_AMOUNT");
    if (variableInterestsPaidAmountCashflowFields != null) {
      variableInterestsPaidAmountCashflowFields.setLabelKey(CASHFLOW_DIALOG_PREFIX + "VARIABLE_INTERESTS_PAID");
      variableInterestsPaidAmountCashflowFields.setVisibilityKey(CASHFLOW_DIALOG_PREFIX + "VARIABLE_INTERESTS_PAID");
    }
  }

  private void updateLateInterestsPaidField() {
    CashflowFields lateInterestsPaidAmountCashflowFields = cashflowFieldsRepository.findByLabelAndLabelKey("Late Interests Paid Amount", CASHFLOW_DIALOG_PREFIX + "LATE_INTERESTS_PAID_AMOUNT");
    if (lateInterestsPaidAmountCashflowFields != null) {
      lateInterestsPaidAmountCashflowFields.setLabelKey(CASHFLOW_DIALOG_PREFIX + "LATE_INTERESTS_PAID");
      lateInterestsPaidAmountCashflowFields.setVisibilityKey(CASHFLOW_DIALOG_PREFIX + "LATE_INTERESTS_PAID");
    }
  }
}
