package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.ApprovedInvestmentPlan;
import com.africinvest.erp.domain.grantManagement.InvestmentPlan;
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
public class InvestmentPlanExtractor {

  private static final int FIRST_ROW_INVESTMENT_PLAN = 29;
  private static final int LAST_ROW_INVESTMENT_PLAN = 36;
  private static final int AWARD_DECISION_VALUE_CELL_INDEX = 1;
  private static final int COMPLETED_DECISION_VALUE_CELL_INDEX = 2;

  public InvestmentPlan extractInvestmentPlanData(Sheet sheet, GrantStatusEnum status) {
    Double completedDecisionCellValue;
    Double awardDecisionCellValue;
    InvestmentPlan investmentPlan = new InvestmentPlan();

    for (int currentRow = FIRST_ROW_INVESTMENT_PLAN; currentRow <= LAST_ROW_INVESTMENT_PLAN; currentRow++) {
      Row row = sheet.getRow(currentRow);
      if (row != null) {

        Cell awardDecisionValue = row.getCell(AWARD_DECISION_VALUE_CELL_INDEX);
        String awardDecisionStringValue = ImportUtils.getCellValue(awardDecisionValue);

        if (awardDecisionStringValue.trim().isEmpty()) {
          throw new RequiredFieldEmptyException("Required Field Empty");
        }

        Cell completedDecisionValue = row.getCell(COMPLETED_DECISION_VALUE_CELL_INDEX);
        String completedDecisionStringValue = ImportUtils.getCellValue(completedDecisionValue);

        if (!status.equals(GrantStatusEnum.DECISION) && completedDecisionStringValue.trim().isEmpty()) {
          throw new RequiredFieldEmptyException("Required Field Empty");
        }

        completedDecisionCellValue = row.getCell(COMPLETED_DECISION_VALUE_CELL_INDEX).getNumericCellValue();
        awardDecisionCellValue = row.getCell(AWARD_DECISION_VALUE_CELL_INDEX).getNumericCellValue();

        setInvestmentPlanFields(currentRow, investmentPlan, awardDecisionCellValue, completedDecisionCellValue);
      }
    }

    return investmentPlan;
  }

  private void setInvestmentPlanFields(int currentRow, InvestmentPlan investmentPlan, Double awardDecision, Double completedDecision) {

    ApprovedInvestmentPlan investment = new ApprovedInvestmentPlan();
    investment.setAwardDecision(awardDecision);
    investment.setCompleted(completedDecision);

    Map<Integer, Consumer<ApprovedInvestmentPlan>> actionMap = new HashMap<>();
    actionMap.put(GrantDecisionFieldsEnum.LAND.getValue(), investmentPlan::setLand);
    actionMap.put(GrantDecisionFieldsEnum.CIVIL_ENGINEERING_EXPENDITURE.getValue(), investmentPlan::setCivilEngineeringExpenditure);
    actionMap.put(GrantDecisionFieldsEnum.FURNISHING_EXPENDITURE.getValue(), investmentPlan::setFurnishingExpenditure);
    actionMap.put(GrantDecisionFieldsEnum.IMPORTED_EQUIPMENT.getValue(), investmentPlan::setImportedEquipment);
    actionMap.put(GrantDecisionFieldsEnum.LOCAL_EQUIPMENT.getValue(), investmentPlan::setLocalEquipment);
    actionMap.put(GrantDecisionFieldsEnum.TRANSPORTATION_EQUIPMENT.getValue(), investmentPlan::setTransportationEquipment);
    actionMap.put(GrantDecisionFieldsEnum.APPROACH_AND_MISCELLANEOUS_EXPENSES.getValue(),
        investmentPlan::setApproachAndMiscellaneousExpenses);
    actionMap.put(GrantDecisionFieldsEnum.WORKING_CAPITAL.getValue(), investmentPlan::setWorkingCapital);

    Consumer<ApprovedInvestmentPlan> action = actionMap.get(currentRow);
    if (action != null) {
      action.accept(investment);
    }
  }
}
