package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.CompanyImportFieldsEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.GrantManagement.DateValueNotAcceptedException;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.exception.SheetNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.Company.ICompanyUpdateService;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.impl.importExcel.CompanyImportParameters;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.math.BigInteger;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@SuppressWarnings("unused")
@Service
@AllArgsConstructor
public class CompanyImport {

  private static final int COMPANY_SHEET_INDEX = 0;
  private static final int VALUE_CELL_INDEX = 1;
  private static final int FIRST_ROW_INDEX = 10;
  private static final int LAST_ROW_INDEX = 19;

  private static final Set<Integer> indexesToSkip = new HashSet<>(Arrays.asList(12, 13));
  public static final int RIB_STANDARD_LENGTH = 20;
  public static final int GRANT_STATUS_DECISION_INDEX = 16;
  private final GrantImportUtils grantImportUtils;
  private final CompanyImportParameters companyImportParameters;
  private final CompanyRepository companyRepository;
  private final ParameterRepository parameterRepository;
  private final CompanyMapper companyMapper;
  private final ICompanyService companyService;
  private final ICompanyUpdateService companyUpdateService;
  private final IImportExceptionHistoryService importExceptionsHistoryService;


  @Transactional
  public Company importCompany(String filePath, GrantStatusEnum status) {
    return this.sheetToCompany(filePath, status);
  }


  @Transactional
  public Company saveCompany(Company generatedCompany, GrantStatusEnum status, String filePath)
      throws AfricinvestEntitySummaryNotFoundException {
    if (generatedCompany != null) {
      Optional<Company> existedCompany = getExistingCompanyIfExist(generatedCompany);
      if (existedCompany.isEmpty()) {
        return saveNewCompany(generatedCompany);
      } else {
        return updateExistingCompany(generatedCompany, existedCompany.get(), status, filePath);
      }
    } else {
      return null;
    }
  }

  @Transactional
  public Company saveNewCompany(Company generatedCompany) {
    return saveCompanyAES(generatedCompany);
  }

  @Transactional
  public Company updateExistingCompany(Company generatedCompany, Company existedCompany, GrantStatusEnum status, String filePath)
      throws AfricinvestEntitySummaryNotFoundException {
    Parameter sicarParameter = parameterRepository.findByTypeAndValue(ParameterTypeEnum.OTHER_COMPANY_TYPE, "SICAR");
    if (existedCompany.getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR)) {
      importExceptionsHistoryService.save(
          importExceptionsHistoryService.createModifyCompanyWithInvestorCategoryException(status, ImportTypeEnum.COMPANY, filePath));
      throw new IllegalArgumentException("company with same ID and category investor already exists ");
    }
    if (sicarParameter != null) {
      if (existedCompany.getCategory().equals(AfricinvestEntityCategoryEnum.OTHER) && (existedCompany.getType().equals(sicarParameter))) {
        importExceptionsHistoryService.save(
            importExceptionsHistoryService.createModifyCompanyWithSicarTypeException(status, ImportTypeEnum.COMPANY, filePath));
        throw new IllegalArgumentException("company with same ID and type sicar already exists ");
      }
    }
    existedCompany.setName(generatedCompany.getName());
    existedCompany.setShortName(generatedCompany.getShortName());
    existedCompany.setRib(generatedCompany.getRib());
    existedCompany.setAddress(generatedCompany.getAddress());
    existedCompany.setLegalForm(generatedCompany.getLegalForm());
    existedCompany.setUniqueIdentifier(generatedCompany.getUniqueIdentifier());
    existedCompany.setIssuanceDate(generatedCompany.getIssuanceDate());
    existedCompany.setHasGrant(true);
    return companyMapper.companyDetailsDtoToCompany(
        companyUpdateService.updateCompany(companyMapper.companyToCompanyDetailsDto(existedCompany)));
  }

  private Company saveCompanyAES(Company generatedCompany) {
    Parameter otherParameter = parameterRepository.findByTypeAndValue(ParameterTypeEnum.OTHER_COMPANY_TYPE, "Other");
    generatedCompany.setCategory(AfricinvestEntityCategoryEnum.OTHER);
    generatedCompany.setType(otherParameter);
    generatedCompany.setHasGrant(true);
    CompanyDto companyDto = companyMapper.companyToCompanyDto(generatedCompany);
    CompanyDetailsDto savedCompany = companyService.saveCompany(companyDto);
    return companyMapper.companyDetailsDtoToCompany(savedCompany);
  }


  private Company sheetToCompany(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, COMPANY_SHEET_INDEX);
    return (sheet != null) ? getCompanyInfoFromSheet(sheet, status, filePath) : null;
  }

  private Company getCompanyInfoFromSheet(Sheet sheet, GrantStatusEnum status, String filePath) {
    Company company = new Company();
    if (!ImportUtils.isSheetEmpty(sheet)) {
      processCompanySheetRows(sheet, status, filePath, company);
      updateCompanyName(company);
      updateCompanyShortName(company);
    }
    return company;
  }

  void updateCompanyName(Company company) {
    company.setName(company.getName() + "-" + company.getUniqueIdentifier());
  }

  void updateCompanyShortName(Company company) {
    company.setShortName(company.getShortName() + "-" + company.getUniqueIdentifier());
  }

  private void processCompanySheetRows(Sheet sheet, GrantStatusEnum status, String filePath, Company company) {
    for (int currentRow = FIRST_ROW_INDEX; currentRow <= LAST_ROW_INDEX; currentRow++) {
      if (GrantImportUtils.shouldSkipRow(indexesToSkip, currentRow)) {
        continue;
      }
      Row row = sheet.getRow(currentRow);
      if (!ImportUtils.isRowEmpty(row)) {
        boolean isRequired = isRequiredField(currentRow, status);
        setCompanyField(sheet, currentRow, company, isRequired, status, filePath);
      }
    }
  }

  private boolean isRequiredField(int currentRow, GrantStatusEnum status) {
    Set<Integer> optionalFieldsIndexes = getOptionalFieldsIndexes(status);
    return !optionalFieldsIndexes.contains(currentRow);
  }

  private Set<Integer> getOptionalFieldsIndexes(GrantStatusEnum status) {
    return (status.equals(GrantStatusEnum.DECISION)) ? new HashSet<>(List.of(GRANT_STATUS_DECISION_INDEX)) : Collections.emptySet();
  }

  private void setCompanyField(Sheet sheet, int currentRow, Company company, boolean isRequiredField, GrantStatusEnum status,
      String filePath) {
    Row row = sheet.getRow(currentRow);
    Cell cell = row.getCell(VALUE_CELL_INDEX);
    String cellValue = ImportUtils.getCellValue(cell);
    if (isRequiredField && cellValue.trim().isEmpty()) {
      importExceptionsHistoryService.save(
          importExceptionsHistoryService.createMissingRequiredFieldException(status, row.getRowNum(), ImportTypeEnum.COMPANY, filePath));
      throw new RequiredFieldEmptyException("Required Field in Company informations is Empty at row " + row.getRowNum());
    } else if (!cellValue.trim().isEmpty()) {
      if (row.getRowNum() == CompanyImportFieldsEnum.COMPANY_NAME.getValue()) {
        company.setName(cellValue);
        company.setShortName(cellValue);
      } else if (row.getRowNum() == CompanyImportFieldsEnum.LEGAL_FORM.getValue()) {
        try {
          company.setLegalForm(companyImportParameters.getLegalFom(cellValue));
        } catch (ParameterNotFoundException e) {
          importExceptionsHistoryService.save(
              importExceptionsHistoryService.createParameterNotFoundException(status, row.getRowNum(), ImportTypeEnum.COMPANY, filePath));
          throw new ParameterNotFoundException("Parameter Company Legal Form Not Found");
        } catch (DuplicatedParameterException e) {
          importExceptionsHistoryService.save(
              importExceptionsHistoryService.createDuplicatedParameterException(status, row.getRowNum(), ImportTypeEnum.COMPANY, filePath));
          throw new DuplicatedParameterException("Parameter Company Legal Form Duplicated");
        }
      } else if (row.getRowNum() == CompanyImportFieldsEnum.UNIQUE_IDENTIFIER.getValue()) {
        company.setUniqueIdentifier(cellValue);
      } else if (row.getRowNum() == CompanyImportFieldsEnum.ISSUANCE_DATE.getValue()) {
        Date issuanceDate = grantImportUtils.getDateValue(cell);
        validateIssueDate(issuanceDate, status, row.getRowNum(), ImportTypeEnum.COMPANY, filePath);
        company.setIssuanceDate(issuanceDate);
      } else if (row.getRowNum() == CompanyImportFieldsEnum.RIB.getValue()) {
        try {
          String rib = GrantImportUtils.getCellValue(cell);
          BigInteger bigIntegerValue = new BigInteger(rib);
          if (rib.length() == RIB_STANDARD_LENGTH) {
            company.setRib(rib);
          } else {
            importExceptionsHistoryService.save(importExceptionsHistoryService.createLengthFieldValueException(status, row.getRowNum(),
                String.valueOf(bigIntegerValue).length(), ImportTypeEnum.COMPANY, filePath));
            throw new IllegalArgumentException("The length of the Rib value must be exactly 20");
          }
        } catch (NumberFormatException | IllegalStateException nfe) {
          importExceptionsHistoryService.save(
              importExceptionsHistoryService.createDataFormatException(status, row.getRowNum(), "number", ImportTypeEnum.COMPANY,
                  filePath));
          throw new NumberFormatException("Numeric value expected for rib value field");

        }
      } else if (row.getRowNum() == CompanyImportFieldsEnum.ADDRESS.getValue()) {
        company.setAddress(cellValue);
      }
    }
  }

  private void validateIssueDate(Date issueDate, GrantStatusEnum status, int field, ImportTypeEnum relatedEntity, String filePath) {
    SimpleDateFormat dateFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    String formattedDate = dateFormat.format(new Date());
    try {
      Date currentDate = dateFormat.parse(formattedDate);
      int comparisonResult = issueDate.compareTo(currentDate);
      if (comparisonResult < 0) {
        System.out.println("Issue date :" + issueDate + " is before current date :" + currentDate);
      } else {
        System.out.println("Issue date :" + issueDate + " is after current date :" + currentDate);
        importExceptionsHistoryService.save(
            importExceptionsHistoryService.createDateFieldValueException(status, field, issueDate, relatedEntity, filePath));
        throw new DateValueNotAcceptedException("Issue date is after current date");
      }
    } catch (ParseException e) {
      throw new RuntimeException(e);
    }
  }

  @Transactional
  public void deleteImportedCompany(Company importedCompany, Company oldCompany) {
    if (oldCompany != null) {
      saveCompanyAES(oldCompany);
    } else {
      companyRepository.deleteById(importedCompany.getId());
    }
  }


  @Transactional
  public Optional<Company> getExistingCompanyIfExist(Company generatedCompany) {
    return isExistCompany(generatedCompany.getUniqueIdentifier());
  }

  @Transactional
  public Optional<Company> getExistingCompanyIfExist(String filePath) {
    try {
      String uniqueIdentifier = grantImportUtils.getCompanyUniqueIdentifierFromSheet(filePath);
      return isExistCompany(uniqueIdentifier);
    } catch (SheetNotFoundException sh) {
      throw new SheetNotFoundException("Sheet with index " + COMPANY_SHEET_INDEX + " Not Found");
    }
  }


  @Transactional
  public Optional<Company> isExistCompany(String uniqueIdentifier) {
    return companyRepository.findByUniqueIdentifier(uniqueIdentifier);
  }
}
