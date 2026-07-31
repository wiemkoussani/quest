package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.FinancialPlan;
import com.africinvest.erp.domain.grantManagement.InvestmentPlan;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.exception.SheetNotFoundException;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@AllArgsConstructor
public class GrantExcelReader {

  private static final int GENERAL_INFOS_SHEET_INDEX = 0;

  private final InvestmentPlanExtractor investmentPlanExtractor;
  private final FinancialPlanExtractor financialPlanExtractor;

  public InvestmentPlan readGrantInvestmentPlanFromExcel(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);

    if (sheet != null) {

      // Extract investment plan data
      return investmentPlanExtractor.extractInvestmentPlanData(sheet, status);

    } else {
      throw new SheetNotFoundException("Project sheet not found in the Excel file.");
    }
  }

  public FinancialPlan readGrantFinancialPlanFromExcel(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);

    if (sheet != null) {

      // Extract investment plan data
      return financialPlanExtractor.extractFinancialPlanData(sheet, status, filePath);

    } else {
      throw new SheetNotFoundException("Project sheet not found in the Excel file.");
    }
  }

}
