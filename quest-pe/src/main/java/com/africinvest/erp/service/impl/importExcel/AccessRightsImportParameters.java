package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.service.impl.accessRights.AccessRightsSpecificationService;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class AccessRightsImportParameters {

  private final InvestorRepository investorRepository;

  private final CompanyRepository companyRepository;

  private final FundRepository fundRepository;

  private final ContactRepository contactRepository;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final ImportCheckDataService importCheckDataservice;

  private final AllGeneralImportParameters allGeneralImportParameters;

  private final IDynamicErrorHandling errorHandler;

  private final AccessRightsSpecificationService accessRightsSpecificationService;

  public Contact getContact(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Contact> contactsResult = contactRepository.findByFullName(errorInfo.getCellValue());
    Contact contact = null;
    if (importCheckDataservice.checkArraySize(errorInfo, contactsResult.size())) {
      boolean hasAccessRights = accessRightsSpecificationService.hasAccessToContact(contactsResult.get(0).getId());
      if (!hasAccessRights) {
        errorInfo.setErrorType(ImportErrorType.FORBIDDEN);
        errorHandler.handleError(errorInfo);
      }
      contact = contactsResult.get(0);

    }
    return contact;
  }

  public Company getCompany(ImportErrorInfo errorInfo, boolean applyAccessRights)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    List<Company> companies = companyRepository.findByShortName(errorInfo.getCellValue());
    if (importCheckDataservice.checkArraySize(errorInfo, companies.size())) {
      Company company = companies.get(0);
      if (applyAccessRights) {
        boolean hasAccessRights = accessRightsSpecificationService.hasAccessToCompany(company.getId());
        if (!hasAccessRights) {
          errorInfo.setErrorType(ImportErrorType.FORBIDDEN);
          errorHandler.handleError(errorInfo);
        }
      }
      return company;
    }

    return null;
  }

  public Company getInPortfolioDealCompany(ImportErrorInfo errorInfo)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    List<Company> inPortfolioDealCompany = companyRepository.getInPortfolioDealCompanies(
        errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, inPortfolioDealCompany.size())
        ? inPortfolioDealCompany.get(0) : null;
  }

  public Investor getInvestor(ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<Investor> investors = investorRepository.findByShortName(errorInfo.getCellValue());
    if (importCheckDataservice.checkArraySize(errorInfo, investors.size())) {
      Investor investor = investors.get(0);
      boolean hasAccessRights = accessRightsSpecificationService.hasAccessToInvestor(investor.getId());
      if (!hasAccessRights) {
        errorInfo.setErrorType(ImportErrorType.FORBIDDEN);
        errorHandler.handleError(errorInfo);
      }
      return investor;
    }
    return null;
  }

  public Fund getFund(ImportErrorInfo errorInfo, boolean applyAccessRights)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<Fund> funds = fundRepository.findByShortName(errorInfo.getCellValue());
    if (importCheckDataservice.checkArraySize(errorInfo, funds.size())) {
      Fund fund = funds.get(0);
      if (applyAccessRights) {
        boolean hasAccessRights = accessRightsSpecificationService.hasAccessToFund(fund.getId());
        if (!hasAccessRights) {
          errorInfo.setErrorType(ImportErrorType.FORBIDDEN);
          errorHandler.handleError(errorInfo);
        }
      }
      return fund;
    }
    return null;
  }

  public Fund getFundsRelatedToPortfolioLoan(ImportErrorInfo errorInfo, boolean applyAccessRights)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<Fund> funds = fundRepository.findByShortName(errorInfo.getCellValue());
    if (importCheckDataservice.checkArraySize(errorInfo, funds.size())) {
      Fund fund = funds.get(0);
      if (applyAccessRights) {
        boolean hasAccessRights = accessRightsSpecificationService.hasAccessToFundRelatedToPortfolioLoan(fund.getId());
        if (!hasAccessRights) {
          errorInfo.setErrorType(ImportErrorType.FORBIDDEN);
          errorHandler.handleError(errorInfo);
        }
      }
      return fund;
    }
    return null;
  }

  public Fund getFundWithEditPermissionOnPortfolioManagement(ImportErrorInfo errorInfo, boolean applyAccessRights)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<Fund> funds = fundRepository.findByShortName(errorInfo.getCellValue());
    if (importCheckDataservice.checkArraySize(errorInfo, funds.size())) {
      Fund fund = funds.get(0);
      if (applyAccessRights) {
        boolean hasAccessRights = accessRightsSpecificationService.hasAccessToFundEditPortfolioManagement(fund.getId());
        if (!hasAccessRights) {
          errorInfo.setErrorType(ImportErrorType.FORBIDDEN);
          errorHandler.handleError(errorInfo);
        }
      }
      return fund;
    }
    return null;
  }

  public Fund getFundCapitalCallRelated(ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<Fund> funds = fundRepository.findByShortName(errorInfo.getCellValue());
    if (importCheckDataservice.checkArraySize(errorInfo, funds.size())) {
      Fund fund = funds.get(0);
      boolean hasAccessRights = accessRightsSpecificationService.hasAccessToFundRelatedToCapitalCall(fund.getId());
      if (!hasAccessRights) {
        errorInfo.setErrorType(ImportErrorType.FORBIDDEN);
        errorHandler.handleError(errorInfo);

      }
      return fund;
    }
    return null;
  }

  public AfricinvestEntity getContactCompany(ImportErrorInfo errorInfo, Cell previousCell)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    AfricinvestEntity entity = null;
    if (previousCell == null || previousCell.getStringCellValue().isEmpty()) {
      errorInfo.setColName(errorInfo.getColName() + " type");
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
    } else {
      String type = previousCell.getStringCellValue().trim();
      switch (type) {
        case "contact" -> {
          entity = this.getContact(errorInfo);
        }
        case "company" -> {
          entity = this.getCompany(errorInfo, true);
        }
        default -> {
          System.out.println("Unsupported type :" + type);
        }
      }
    }
    return entity;
  }

  public List<AfricinvestEntity> getUserContact(ImportErrorInfo errorInfo, String type)
      throws ResultNotFoundException, SecurityException, IOException, NotUniqueResultException, InvalidContentException, IncorrectException, MandatoryFieldException, BooleanException, AlreadyExistException, AccessRightsException {
    List<AfricinvestEntity> entities = new ArrayList<>();
    switch (type) {
      case "user" -> {
        entities.add(allGeneralImportParameters.getOwner(errorInfo));
      }
      case "contact" -> {
        entities.add(this.getContact(errorInfo));
      }
      default -> {
        System.out.println("Unsupported type :" + type);
      }
    }
    return entities;
  }

  public AfricinvestEntityDto getUserContactCompany(ImportErrorInfo errorInfo, String type)
      throws ResultNotFoundException, SecurityException, IOException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    AfricinvestEntity entity = null;
    switch (type) {
      case "user" -> {
        entity = allGeneralImportParameters.getOwner(errorInfo);
      }
      case "contact" -> {
        entity = this.getContact(errorInfo);
      }
      case "company" -> {
        entity = this.getCompany(errorInfo, true);
      }
      default -> {
        System.out.println("Unsupported type :" + type);
      }
    }
    return entity != null ? africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(entity) : null;
  }
}
