package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.DecisionFinancialPlan;
import com.africinvest.erp.domain.grantManagement.FinancialPlan;
import com.africinvest.erp.enumerations.grantmanagement.GrantDecisionFieldsEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.utils.ImportUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@AllArgsConstructor
public class FinancialPlanExtractor {

  private static final int AMOUNT_VALUE_CELL_INDEX = 9;
  private static final int PERCENTAGE_DECISION_VALUE_CELL_INDEX = 10;
  private static final int FIRST_ROW_FINANCIAL_PLAN = 2;
  private static final int LAST_ROW_FINANCIAL_PLAN = 15;

  public FinancialPlan extractFinancialPlanData(Sheet sheet, GrantStatusEnum status, String filePath) {
    FinancialPlan financialPlan = new FinancialPlan();

    for (int currentRow = FIRST_ROW_FINANCIAL_PLAN; currentRow <= LAST_ROW_FINANCIAL_PLAN; currentRow++) {
      Row row = sheet.getRow(currentRow);
      if (row != null) {
        Double amountCellValue;
        Double percentageCellValue;

        Cell amountValue = row.getCell(AMOUNT_VALUE_CELL_INDEX);
        String amountStringValue = ImportUtils.getCellValue(amountValue);

        if (amountStringValue.trim().isEmpty()) {
          //  importExceptionsHistoryService.createMissingRequiredFieldException(status, row.getRowNum(), ImportTypeEnum.FINANCIAL_PLAN, filePath);
          throw new RequiredFieldEmptyException("Required Field Empty");
        }

        Cell percentageValue = row.getCell(PERCENTAGE_DECISION_VALUE_CELL_INDEX);
        String percentageStringValue = ImportUtils.getCellValue(percentageValue);

        if (!status.equals(GrantStatusEnum.DECISION) && percentageStringValue.trim().isEmpty()) {
          //  importExceptionsHistoryService.createMissingRequiredFieldException(status, row.getRowNum(), ImportTypeEnum.FINANCIAL_PLAN, filePath);
          throw new RequiredFieldEmptyException("Required Field Empty");
        }

        amountCellValue = row.getCell(AMOUNT_VALUE_CELL_INDEX).getNumericCellValue();
        percentageCellValue = row.getCell(PERCENTAGE_DECISION_VALUE_CELL_INDEX).getNumericCellValue();

        setFinancialPlanFields(currentRow, financialPlan, amountCellValue, percentageCellValue);
      }
    }

    return financialPlan;
  }

  private void setFinancialPlanFields(int currentRow, FinancialPlan financialPlan, Double amount, Double percentage) {

    DecisionFinancialPlan decisionFinancialPlan = new DecisionFinancialPlan();
    decisionFinancialPlan.setAmount(amount);
    decisionFinancialPlan.setPercentage(percentage);

    Map<Integer, Consumer<DecisionFinancialPlan>> actionMap = new HashMap<>();
    actionMap.put(GrantDecisionFieldsEnum.SOCIAL_CAPITAL.getValue(), financialPlan::setSocialCapital);
    actionMap.put(GrantDecisionFieldsEnum.EQUITY_CAPITAL.getValue(), financialPlan::setEquityCapital);
    actionMap.put(GrantDecisionFieldsEnum.ASSOCIATED_CURRENT_ACCOUNTS.getValue(), financialPlan::setAssociatedCurrentAccounts);
    actionMap.put(GrantDecisionFieldsEnum.TERM_CREDIT.getValue(), financialPlan::setTermCredit);
    actionMap.put(GrantDecisionFieldsEnum.MEDIUM_TERM_CREDIT.getValue(), financialPlan::setMediumTermCredit);
    actionMap.put(GrantDecisionFieldsEnum.SHORT_TERM_CREDIT.getValue(), financialPlan::setShortTermCredit);
    actionMap.put(GrantDecisionFieldsEnum.LEASING_CREDIT.getValue(), financialPlan::setLeasingCredit);
    actionMap.put(GrantDecisionFieldsEnum.FOREIGN_CREDIT.getValue(), financialPlan::setForeignCredit);
    actionMap.put(GrantDecisionFieldsEnum.LOCAL_SUPPLIER_CREDIT.getValue(), financialPlan::setLocalSupplierCredit);
    actionMap.put(GrantDecisionFieldsEnum.FOREIGN_SUPPLIER_CREDIT.getValue(), financialPlan::setForeignSupplierCredit);
    actionMap.put(GrantDecisionFieldsEnum.CAPITAL_INCREASE.getValue(), financialPlan::setCapitalIncrease);
    actionMap.put(GrantDecisionFieldsEnum.OTHER_CREDIT.getValue(), financialPlan::setOtherCredit);
    actionMap.put(GrantDecisionFieldsEnum.ENDOWMENT.getValue(), financialPlan::setEndowment);
    actionMap.put(GrantDecisionFieldsEnum.DONATION.getValue(), financialPlan::setDonation);

    Consumer<DecisionFinancialPlan> action = actionMap.get(currentRow);
    if (action != null) {
      action.accept(decisionFinancialPlan);
    }
  }
}
