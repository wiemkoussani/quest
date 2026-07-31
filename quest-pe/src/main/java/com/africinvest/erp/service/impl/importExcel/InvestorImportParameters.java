package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.InvestorTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Investor.IInvestorCheckService;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class InvestorImportParameters {

  private final ParameterRepository parameterRepository;
  private final ImportCheckDataService importCheckDataservice;
  private final IDynamicErrorHandling errorHandler;
  private final IInvestorCheckService investorCheckService;
  private final AccessRightsImportParameters accessRightsImportParameters;

  public String getShortName(ImportErrorInfo errorInfo, Set<String> names)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    boolean exists = Boolean.TRUE.equals(investorCheckService.checkShortNameExistence(cellValue));
    if (exists || names.contains(cellValue)) {
      errorInfo.setErrorType(ImportErrorType.DUPLICATED);
      errorHandler.handleError(errorInfo);
    }
    return cellValue;
  }

  public Parameter getInvestorCategory(ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<Parameter> investorsCategories = parameterRepository.findParameterByValueAndType(
        errorInfo.getCellValue(), ParameterTypeEnum.INVESTOR_CATEGORY);
    return importCheckDataservice.checkArraySize(errorInfo, investorsCategories.size())
        ? investorsCategories.get(0) : null;
  }

  public InvestorTypeEnum getInvestorType(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    switch (errorInfo.getCellValue()) {
      case ("DFI") -> {
        return InvestorTypeEnum.DFI;
      }
      case ("Private") -> {
        return InvestorTypeEnum.PRIVATE;
      }
      case ("Public") -> {
        return InvestorTypeEnum.PUBLIC;
      }
      default -> {
        errorInfo.setErrorType(ImportErrorType.INVALID);
        errorHandler.handleError(errorInfo);
        return null;
      }
    }
  }

  public AfricinvestEntity getInvestorEntity(ImportErrorInfo errorInfo, String type)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    AfricinvestEntity entity = null;
    switch (type.trim()) {
      case "contact" -> {
        entity = accessRightsImportParameters.getContact(errorInfo);
      }
      case "company" -> {
        entity = accessRightsImportParameters.getCompany(errorInfo, true);
      }
      default -> {
        System.out.println("Placement agent not supported: " + type.trim());
      }
    }
    if (entity != null && entity.getSummary() != null && (Boolean.TRUE.equals(
        investorCheckService.checkInvestorNameExistence(entity.getSummary().getName())))) {
      errorInfo.setErrorType(ImportErrorType.DUPLICATED);
      errorHandler.handleError(errorInfo);
    }
    return entity;
  }

  public AfricinvestEntityEnumType getInvestorEntityEnumType(String type)
      throws SecurityException {
    AfricinvestEntityEnumType entityType = null;
    switch (type.trim()) {
      case "contact" -> entityType = AfricinvestEntityEnumType.CONTACT;
      case "company" -> entityType = AfricinvestEntityEnumType.COMPANY;
      default -> {
        System.out.println("Investor entity type not supported: " + type.trim());
      }
    }
    return entityType;
  }

  public List<AfricinvestEntity> getPlacementAgent(ImportErrorInfo errorInfo, String type)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    List<AfricinvestEntity> entities = new ArrayList<>();
    switch (type.trim()) {
      case "contact" -> {
        Contact contact = accessRightsImportParameters.getContact(errorInfo);
        if (contact != null) {
          AfricinvestEntity e = new AfricinvestEntity();
          e.setId(contact.getId());
          entities.add(e);
        }
      }
      case "company" -> {
        Company company = accessRightsImportParameters.getCompany(errorInfo, true);
        if (company != null) {
          AfricinvestEntity e = new AfricinvestEntity();
          e.setId(company.getId());
          entities.add(e);

        }
      }
      default -> {
        System.out.println("Placement agent type not supported: " + type.trim());
      }
    }
    return entities;
  }
}
