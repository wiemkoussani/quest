package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financial.FinancialInsurance;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.exception.InvalidContentException;
import com.africinvest.erp.exception.MandatoryFieldException;
import com.africinvest.erp.exception.NotUniqueResultException;
import com.africinvest.erp.exception.ResultNotFoundException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.Logger;
import org.apache.poi.hssf.usermodel.HSSFSheet;

public interface IFinancialInsuranceImport {

  FinancialInsurance getFinancialInsuranceFromSheet(HSSFSheet sheet, int colNumber,
      int rowNum,
      FileInputStream fileInputStream, Logger logger, AIUser user, Company company)
      throws ResultNotFoundException, NotUniqueResultException, IOException, InvalidContentException,
      MandatoryFieldException;
}
