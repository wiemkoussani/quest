package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.loan.LoanPortionDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.LoanType;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.impl.accessRights.AccessRightsSpecificationService;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class LoanImportParameters {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.PORTFOLIO_LOAN;
  private final IDynamicErrorHandling errorHandler;
  private final IFundCashflowService fundCashflowService;
  private final LoanRepository loanRepository;
  private final DealRepository dealRepository;
  private final AccessRightsSpecificationService accessRightsSpecificationService;
  private final IAfricinvestEntityService africinvestEntityServiceImpl;

  public boolean checkNameExistence(String name, Set<String> names) {
    return loanRepository.countByName(name) > 0 || names.contains(name);
  }

  public LoanType getLoanType(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<String> types = Arrays.asList("Linear", "Constant", "Bullet");
    String cellValue = errorInfo.getCellValue();
    if (!types.contains(cellValue)) {
      errorInfo.setErrorType(ImportErrorType.INVALID);
      errorHandler.handleError(errorInfo);
    }
    switch (cellValue) {
      case ("Linear") -> {
        return LoanType.LINEAR;
      }
      case ("Constant") -> {
        return LoanType.CONSTANT;
      }
      case ("Bullet") -> {
        return LoanType.BULLET;
      }
      default -> {
        return null;
      }
    }
  }

  public void checkFundCompanyCompatibility(boolean isDynamic, AfricinvestEntity fund, AfricinvestEntity company,
      List<ImportErrorDto> errorsList, AIUser user)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (fund != null && company != null) {
      boolean result = fundCashflowService.fundAndCompanyValidation(fund.getId(), company.getId())
          .get("result");
      if (!result) {
        ImportErrorInfo errorInfo = ImportErrorInfo.builder()
            .importInfo(new ImportInfo(importTypeEnum, isDynamic, errorsList, 0, 0, user))
            .colName("").colName("").errorType(ImportErrorType.FUNDCOMPANYINCOMPATIBLE)
            .build();
        errorHandler.handleError(errorInfo);
      }
    }
  }

  public void checkFundInvestorCompatibility(boolean isDynamic, AfricinvestEntity investor, AfricinvestEntity fund,
      List<ImportErrorDto> errorsList, AIUser user)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (investor != null && fund != null) {
      boolean result = africinvestEntityServiceImpl.getEntitySummariesByFundAndTypes(fund.getId(), false, "", Arrays.asList(
              AfricinvestEntityEnumType.INVESTOR)).stream().map(AfricinvestEntityDto::getId).collect(Collectors.toSet())
          .contains(investor.getId());
      if (!result) {
        ImportErrorInfo errorInfo = ImportErrorInfo.builder()
            .importInfo(new ImportInfo(importTypeEnum, isDynamic, errorsList, 0, 0, user))
            .colName("").colName("").errorType(ImportErrorType.INVALID)
            .build();
        errorHandler.handleError(errorInfo);
      }
    }
  }

  public void checkDatesValidity(ImportErrorInfo errorInfo, Date date, Date minDate, Date maxDate)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (date != null && minDate != null && maxDate != null && maxDate.before(minDate)) {
      DateFormat dateFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
      errorInfo.setErrorType(ImportErrorType.INVALID);
      errorInfo.setCellValue(dateFormat.format((date)));
      errorHandler.handleError(errorInfo);
    }
  }

  public boolean checkPortionValidity(Loan loan, LoanPortionDto loanPortion) {
    if (loanPortion.getRepaymentDate() != null && loanPortion.getPrincipal() != null
        && loanPortion.getInterestRate() != null) {
      if ((loan.getType() == LoanType.BULLET || loan.isCapitalizedInterest())
          && loanPortion.getInterestsCapitalization() == null) {
        return false;
      }
      return true;
    } else {
      return false;
    }
  }

  public boolean checkAccessRightsPermission(Loan loan) {
    if (loan.getBeneficiary() != null && loan.getLender() != null) {
      Deal deal = dealRepository.findDealByFundIdAndCompanyId(loan.getLender().getId(),
          loan.getBeneficiary().getId());
      if (deal != null) {
        return accessRightsSpecificationService.hasAccessToDealLoanEdit(deal.getId());
      }
    }
    return true;
  }
}
