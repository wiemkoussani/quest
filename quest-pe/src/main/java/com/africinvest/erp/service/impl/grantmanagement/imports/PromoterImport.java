package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.PromoterFieldsEnum;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.service.Crm.IContactSaveService;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.impl.importExcel.ContactImportParameters;
import com.africinvest.utils.ImportUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@SuppressWarnings("unused")
@Service
@AllArgsConstructor
public class PromoterImport {

  private static final int PROMOTER_SHEET_INDEX = 0;
  private static final int FIRST_ROW_INDEX = 1;
  private static final int LAST_ROW_INDEX = 5;
  private static final int VALUE_CELL_INDEX = 1;
  private static final int LIMIT_SPLIT_FULLNAME_STRING = 2;
  private final IImportExceptionHistoryService importExceptionHistoryService;
  private final IContactSaveService contactSaveService;

  private final ContactMapper contactMapper;
  private final ContactRepository contactRepository;
  private final ContactImportParameters contactImportParameters;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;


  @Transactional
  public Contact importPromoter(String filePath, GrantStatusEnum status) {
    return this.sheetToPromoter(filePath, status);
  }

  @Transactional
  public Contact savePromoter(Contact promoter, Company savedCompany) throws AfricinvestEntitySummaryNotFoundException {
    if (promoter != null) {
      this.setPromoterEmployer(promoter, savedCompany);
      ContactDto promoterDto = contactMapper.contactToContactDto(promoter);
      Optional<Contact> existingPromoter = isExistPromoter(promoter.getCinPassport());
      if (existingPromoter.isEmpty()) {
        return contactMapper.contactDtoToContact(contactSaveService.saveContact(promoterDto));
      } else {
        return updatePromoter(promoter, existingPromoter);
      }
    } else {
      return null;
    }
  }

  @Transactional
  public Contact updatePromoter(Contact promoter, Optional<Contact> existingPromoter) throws AfricinvestEntitySummaryNotFoundException {
    existingPromoter.ifPresent(contact -> promoter.setId(contact.getId()));
    ContactDto promoterDto = contactMapper.contactToContactDto(promoter);
    return contactMapper.contactDtoToContact(contactSaveService.saveContact(promoterDto));
  }

  @Transactional
  public Optional<Contact> isExistPromoter(String cinPassport) {
    Optional<Contact> contactOptional = contactRepository.findByCinPassport(cinPassport);
    if (contactOptional.isPresent()) {
      Contact contact = contactOptional.get();
      contact.getInfo().size();
    }
    return contactOptional;
  }

  private Contact sheetToPromoter(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, PROMOTER_SHEET_INDEX);
    if (sheet != null) {
      return getPromoterInfosFromSheet(sheet, status, filePath);
    }
    return null;
  }

  private Contact getPromoterInfosFromSheet(Sheet sheet, GrantStatusEnum status, String filePath) {
    Contact contact = new Contact();
    if (!ImportUtils.isSheetEmpty(sheet)) {
      for (int i = FIRST_ROW_INDEX; i <= LAST_ROW_INDEX; i++) {
        Row row = sheet.getRow(i);
        if (!ImportUtils.isRowEmpty(row)) {
          this.setContactFields(sheet, i, contact, status, filePath);
        }
      }
      contact.setJob(contactImportParameters.getPromoterJobTitleParameter());
    }
    return contact;
  }

  private List<String> getFirstNameAndLastNameFromFullNameCell(String fullName) {
    String[] splitFullName = fullName.split(" ", LIMIT_SPLIT_FULLNAME_STRING);

    String firstName = splitFullName[0];
    String lastName = splitFullName.length > 1 ? splitFullName[1] : "";

    return Arrays.asList(firstName, lastName);
  }

  private void setContactFields(Sheet sheet, int currentRow, Contact contact, GrantStatusEnum status, String filePath) {
    final int MIN_CIN_VALUE_LENGTH = 6;
    final int MIN_PHONE_VALUE_LENGTH = 8;
    final int MAX_PHONE_VALUE_LENGTH = 15;

    Address address = new Address();
    List<ContactInfo> infos = new ArrayList<>();
    Row row = sheet.getRow(currentRow);
    Cell cell = row.getCell(VALUE_CELL_INDEX);
    String cellValue = GrantImportUtils.getCellValue(cell);
    if (cellValue.trim().isEmpty()) {
      importExceptionHistoryService.save(
          importExceptionHistoryService.createMissingRequiredFieldException(status, row.getRowNum(), ImportTypeEnum.CONTACT, filePath));
      throw new RequiredFieldEmptyException("Required field for promoter details empty in row " + currentRow);
    } else {
      try {
        if (row.getRowNum() == PromoterFieldsEnum.FULLNAME.getValue()) {
          List<String> firstNameAndLastName = getFirstNameAndLastNameFromFullNameCell(cellValue);
          contact.setFirstName(firstNameAndLastName.get(0));
          contact.setLastName(firstNameAndLastName.get(1));
        } else if (row.getRowNum() == PromoterFieldsEnum.NATIONALITY.getValue()) {
          contact.setNationality(contactImportParameters.getNationality(cellValue));
        } else if (row.getRowNum() == PromoterFieldsEnum.CINPASSPORT.getValue()) {
          if (cellValue.length() >= MIN_CIN_VALUE_LENGTH) {
            contact.setCinPassport(cellValue);
          } else {
            throw new IllegalArgumentException("The length of the cin must be at least 6");
          }
        } else if (row.getRowNum() == PromoterFieldsEnum.ADDRESS.getValue()) {
          address.setAddress(cellValue);
          contact.getAddresses().add(address);
        } else if (row.getRowNum() == PromoterFieldsEnum.PHONE.getValue()) {
          if (cellValue.length() >= MIN_PHONE_VALUE_LENGTH && cellValue.length() <= MAX_PHONE_VALUE_LENGTH) {
            ContactInfo info = new ContactInfo();
            info.setValue(cellValue);
            info.setMain(true);
            info.setInfoType(ContactInfoEnum.PHONE);
            infos.add(info);
            contact.setInfo(infos);
            contact.setMainPhone(cellValue);
          } else {
            throw new IllegalArgumentException("The length of the phone number must be in [8..15]");
          }

        }
      } catch (ParameterNotFoundException pr) {
        importExceptionHistoryService.save(
            importExceptionHistoryService.createParameterNotFoundException(status, row.getRowNum(), ImportTypeEnum.CONTACT, filePath));
        throw new ParameterNotFoundException("Promoter Parameter Not Found");
      } catch (DuplicatedParameterException d) {
        importExceptionHistoryService.save(
            importExceptionHistoryService.createDuplicatedParameterException(status, row.getRowNum(), ImportTypeEnum.CONTACT, filePath));
        throw new DuplicatedParameterException("Promoter Parameter Duplicated");
      } catch (NumberFormatException nfe) {
        importExceptionHistoryService.save(
            importExceptionHistoryService.createDataFormatException(status, row.getRowNum(), "Number", ImportTypeEnum.CONTACT, filePath));
        throw new NumberFormatException("Expected Number value for row : " + row.getRowNum());
      } catch (IllegalArgumentException nfe) {
        importExceptionHistoryService.save(
            importExceptionHistoryService.createLengthFieldValueException(status, row.getRowNum(), cellValue.length(),
                ImportTypeEnum.CONTACT, filePath));
        if (row.getRowNum() == PromoterFieldsEnum.PHONE.getValue()) {
          throw new IllegalArgumentException("The length of the phone number must be in [8..15]");
        } else {
          throw new IllegalArgumentException("The length of the cin must be at least 6");
        }
      }
    }
  }

  @Transactional
  public void deleteImportedPromoter(Contact importedPromoter, Contact oldContact) throws AfricinvestEntitySummaryNotFoundException {
    if (oldContact != null) {
      ContactDto promoterDto = contactMapper.contactToContactDto(oldContact);
      contactSaveService.saveContact(promoterDto);
    } else {
      contactRepository.deleteById(importedPromoter.getId());
    }
  }

  @Transactional
  public Optional<Contact> getExistingPromoterIfExist(String filePath) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, PROMOTER_SHEET_INDEX);
    Row row = sheet.getRow(PromoterFieldsEnum.CINPASSPORT.getValue());
    Cell cell = row.getCell(VALUE_CELL_INDEX);
    return isExistPromoter(GrantImportUtils.getCellValue(cell));
  }

  private void setPromoterEmployer(Contact promoter, Company savedCompany) {
    if (savedCompany != null) {
      AfricinvestEntitySummary company = africinvestEntitySummaryRepository.findByAfricinvestEntity_Id(savedCompany.getId());
      company.setCategory(AfricinvestEntityCategoryEnum.OTHER);
      company.setType(AfricinvestEntityEnumType.COMPANY);
      promoter.setEmployerShortcut(company);
    }
  }
}
