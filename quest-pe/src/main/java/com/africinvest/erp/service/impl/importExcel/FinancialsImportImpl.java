package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financial.Financial;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.exception.InvalidContentException;
import com.africinvest.erp.exception.MandatoryFieldException;
import com.africinvest.erp.exception.NotUniqueResultException;
import com.africinvest.erp.exception.ResultNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.financial.FinancialRepository;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.service.importExcel.IFinancialBankingImport;
import com.africinvest.erp.service.importExcel.IFinancialClassicImport;
import com.africinvest.erp.service.importExcel.IFinancialInsuranceImport;
import com.africinvest.erp.service.importExcel.IFinancialsImport;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FinancialsImportImpl implements IFinancialsImport {

  private final org.slf4j.Logger logger = LoggerFactory.getLogger(this.getClass());
  private final CompanyRepository companyRepository;
  private final FinancialRepository financialRepository;
  private final NotificationRepository notifRepository;
  private final IFinancialBankingImport financialBankingImport;
  private final IFinancialInsuranceImport financialInsuranceImport;
  private final IFinancialClassicImport financialClassicImport;
  @Value("${application.temporaryFileImport}")
  private String importPath;

  @Transactional
  public void importFinancials(File file, AIUser user) {
    List<Financial> transformedFinancials = null;
    try {
      // String fileName = convertCSVToXLS(file);
      transformedFinancials = FileToFinancials(file, user);
      Notification notification = new Notification();
      notification.setUser(user);
      notification.setDate(new Date());
      notification.setStatus(NotificationStatusEnum.SUCCESS);
      notification.setTitle("Import Financials");
      notification.setDescription(
          "The import of " + file.getName() + " has been successfully made!");
      notifRepository.save(notification);
    } catch (NotUniqueResultException | InvalidContentException | ResultNotFoundException |
             IOException
             | MandatoryFieldException e) {
      logger.error("An error occurred", e);
    }

    financialRepository.saveAll(transformedFinancials);

  }

  private List<Financial> FileToFinancials(File file, AIUser user) throws NotUniqueResultException,
      InvalidContentException, ResultNotFoundException, IOException, MandatoryFieldException {
    // String filePath = importPath + fileName;
    // File file = new File(filePath);
    FileInputStream fileInputStream = new FileInputStream(file);
    HSSFSheet sheet = getSheet(fileInputStream);
    List<Financial> financials = new ArrayList<Financial>();
    financials = getAllFinancialsFromSheet(sheet, fileInputStream, user);
    file.delete();
    return financials;
  }

  private List<Financial> getAllFinancialsFromSheet(HSSFSheet sheet,
      FileInputStream fileInputStream, AIUser user)
      throws ResultNotFoundException, NotUniqueResultException, IOException, MandatoryFieldException,
      InvalidContentException {
    Logger logger = logger();
    List<Financial> financials = new ArrayList<Financial>();
    String cellValue = null;
    int colNumber = sheet.getRow(0).getLastCellNum();
    for (int i = 1; i <= sheet.getLastRowNum(); i++) {
      for (int j = 0; j < colNumber; j++) {
        String colName = sheet.getRow(0).getCell(j).getStringCellValue().replace(" (*)", "");
        ;
        Cell cell = sheet.getRow(i).getCell(j);
        if (cell != null) {
          int cellType = sheet.getRow(i).getCell(j).getCellType();
          if (cellType != 0) {
            cellValue = sheet.getRow(i).getCell(j).getStringCellValue().trim();
          }
        } else {
          cellValue = "";
        }

        if (colName.equalsIgnoreCase("company")) {
          List<Company> company = companyRepository.findByShortName(cellValue);
          if (company.isEmpty() || cellValue.trim().isEmpty()) {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setDate(new Date());
            notification.setStatus(NotificationStatusEnum.ERROR);
            notification.setTitle("Import Financials");
            notification.setDescription("Company does not exist! (Ligne:" + i + " cell:" + j + ")");
            notifRepository.save(notification);
            throw new ResultNotFoundException();
          } else if (company.size() > 1) {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setDate(new Date());
            notification.setStatus(NotificationStatusEnum.ERROR);
            notification.setTitle("Import Financials");
            notification.setDescription(
                "Too many companies found! (Ligne:" + i + " cell:" + j + ")");
            notifRepository.save(notification);
            throw new NotUniqueResultException();
          } else {
            // impactClassic.setCompany(company.get(0));

            if (company.get(0).getFinancialESGSector().getValue().equalsIgnoreCase("Classic")) {
              financials.add((Financial) financialClassicImport.getFinancialClassicFromSheet(sheet, colNumber, i,
                  fileInputStream, logger, user, company.get(0)));
              break;
            } else if (company.get(0).getFinancialESGSector().getValue()
                .equalsIgnoreCase("Insurance")) {
              financials.add((Financial) financialInsuranceImport.getFinancialInsuranceFromSheet(sheet, colNumber, i,
                  fileInputStream, logger, user, company.get(0)));
              break;
            } else if (company.get(0).getFinancialESGSector().getValue()
                .equalsIgnoreCase("Banking")) {
              financials.add((Financial) financialBankingImport.getFinancialBankingFromSheet(sheet, colNumber, i,
                  fileInputStream, logger, user, company.get(0)));
              break;
            }
          }

        }
      }
    }
    return financials;
  }


  private Logger logger() throws SecurityException, IOException {
    FileHandler fh;
    String className = this.getClass().getSimpleName();
    Logger logger = Logger.getLogger(className);
    String filePath = importPath + "LogFile.log";
    fh = new FileHandler(filePath);
    logger.addHandler(fh);
    SimpleFormatter formatter = new SimpleFormatter();
    fh.setFormatter(formatter);
    fh.close();
    return logger;

  }

  private HSSFSheet getSheet(FileInputStream fileInputStream) {
    HSSFWorkbook workbook = null;
    try {
      workbook = new HSSFWorkbook(fileInputStream);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    HSSFSheet sheet = workbook.getSheetAt(1);
    return sheet;
  }
}
