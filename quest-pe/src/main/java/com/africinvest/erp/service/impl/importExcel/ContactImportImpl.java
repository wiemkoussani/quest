package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.crm.KycContact;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.importExcel.contacts.ExtractedContactDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.FatcaStatusEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.service.Crm.IContactSaveService;
import com.africinvest.erp.service.Crm.IContactService;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.importExcel.IContactImport;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.DateUtileService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import com.africinvest.utils.constants.RegexConstants;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.EnumUtils;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactImportImpl implements IContactImport {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.CONTACT;
  public static final Integer MAX_ROWS = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  private final Integer headerRow = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.TEMPLATE_HEADERS_ROW);
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final CompanyRepository companyRepository;
  private final ContactRepository contactRepository;
  private final DateUtileService dateUtileService;
  private final ImportNotificationUtilService notificationUtil;
  private final IContactService contactService;
  private final IContactSaveService contactSaveService;
  private final IImportService importService;
  private final IDynamicErrorHandling errorHandler;
  private final ContactImportParameters contactImportParameters;
  private final ImportParameters importParameters;
  private final ContactMapper contactMapper;
  private final IDataValidationService dataValidationService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final CustomFieldImportParameters customFieldImportParameters;
  private final AccessRightsImportParameters accessRightsImportParameters;
  private final AllGeneralImportParameters allGeneralImportParameters;
  @Value("${application.client}")
  private String client;
  @Value("${application.temporaryFileImport}")
  private String importPath;

  // old contact import with notification
  @Transactional
  public void importContacts(File file, AIUser user) throws IOException {
    try {
      LinkedHashMap<Contact, ImportInfoDto> generatedContacts = this.sheetToContacts(new FileInputStream(file), user,
          false);
      List<Contact> contactsToImport = generatedContacts.keySet().stream().toList();
      if (!contactsToImport.isEmpty()) {
        contactsToImport.forEach(contact -> {
          try {
            this.saveContact(this.setContactDto(contact));
          } catch (AfricinvestEntitySummaryNotFoundException e) {
            throw new RuntimeException(e);
          }
        });
        this.notificationUtil.sendSuccessNotification(file.getName(), importTypeEnum, user);
      } else {
        notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | AccessRightsException e) {
      logger.error("An error occurred", e);
    } catch (InvalidFormatException e) {
      throw new RuntimeException(e);
    }
    Files.deleteIfExists(file.toPath());
  }

  // new dynamic contact import
  @Transactional
  public List<EnabledEntity> saveContactsDynamic(Long templateId, Long fileId,
      List<ExtractedContactDto> contactsInfo, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException, AfricinvestEntitySummaryNotFoundException {
    Workbook templateWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(templateId));
    Workbook fileWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(fileId));
    Sheet templateSheet = templateWorkbook.getSheetAt(1);
    ArrayList<Integer> deletedRows = new ArrayList<>();
    for (ExtractedContactDto info : contactsInfo) {
      this.saveContact(info.getEntity());
      deletedRows.add(info.getRow());
    }
    ImportUtils.removeRowsAndShift(templateSheet, fileWorkbook, selectedSheets, selectedColumns,
        deletedRows, enabledEntities);
    importService.writeWorkbooks(templateId, fileId, templateWorkbook, fileWorkbook);
    this.notificationUtil.sendImportNotification(contactsInfo.isEmpty(), importTypeEnum, user);
    return enabledEntities;
  }

  public void saveContact(ContactDto contactDto) throws AfricinvestEntitySummaryNotFoundException {
    ContactDto savedContactDto = contactSaveService.saveContact(contactDto);
    contactDto.getKyc().setContact(savedContactDto.getId());
    savedContactDto.setKyc(contactDto.getKyc());
    contactService.saveKycContact(savedContactDto.getKyc());
  }

  public ContactDto setContactDto(Contact contact) {
    ContactDto dto = contactMapper.contactToContactDto(contact);
//    contactService.setContactInfo(contact, dto);
    return dto;
  }

  // new dynamic contact import
  public List<ExtractedContactDto> getContactsDynamic(Long id, AIUser user) {
    InputStream fileInputStream = importService.getFileInputStream(id);
    LinkedHashMap<Contact, ImportInfoDto> generatedContacts;
    List<ExtractedContactDto> contactsToImport = new ArrayList<>();
    try {
      generatedContacts = this.sheetToContacts(fileInputStream, user, true);
      for (Map.Entry<Contact, ImportInfoDto> entry : generatedContacts.entrySet()) {
        ExtractedContactDto extractedContactDto = new ExtractedContactDto(
            this.setContactDto(entry.getKey()), entry.getValue().getRow(),
            entry.getValue().getErrors());
        contactsToImport.add(extractedContactDto);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | InvalidFormatException | AccessRightsException e) {
      logger.error("An error occurred", e);
    }
    return contactsToImport;
  }

  public LinkedHashMap<Contact, ImportInfoDto> sheetToContacts(InputStream fileInputStream, AIUser user,
      boolean isDynamic) throws NotUniqueResultException,
      InvalidContentException, ResultNotFoundException, MandatoryFieldException, SecurityException, IOException,
      BooleanException, IncorrectException, AlreadyExistException, InvalidFormatException, AccessRightsException {
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    Sheet sheet = ImportUtils.getSheet(workbook, (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    fileInputStream.close();
    workbook.close();
    if (sheet == null) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.WRONG_TEMPLATE, user);
      return new LinkedHashMap<>();
    } else {
      return getAllContactsFromSheet(sheet, user, isDynamic);
    }
  }

  public LinkedHashMap<Contact, ImportInfoDto> getAllContactsFromSheet(Sheet sheet, AIUser user,
      boolean isDynamic)
      throws SecurityException, IOException, MandatoryFieldException, BooleanException, InvalidContentException,
      ResultNotFoundException, NotUniqueResultException, IncorrectException, AlreadyExistException, AccessRightsException {
    int colNumber = sheet.getRow(headerRow).getLastCellNum();
    List<String> mainMails = new ArrayList<>();
    LinkedHashMap<Contact, ImportInfoDto> contacts = new LinkedHashMap<>();
    if (ImportUtils.isSheetEmpty(sheet)) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
    } else {
      List<TemplateHeader> templateHeaders = dataValidationService.getTemplateHeaders(importTypeEnum);
      List<String> requiredHeaders = TemplateExportHeaderUtils.getRequiredHeaders(templateHeaders);
      List<CustomFieldDto> customFieldDtos = templateGenerationService.getCustomFieldsByImportType(importTypeEnum);
      for (int i = headerRow + 1; i <= MAX_ROWS + headerRow + 1; i++) {
        if (!ImportUtils.isRowEmpty(sheet.getRow(i))) {
          List<CustomField> customFields = templateGenerationService.customFieldDtosToCustomFields(customFieldDtos);
          Address address = new Address();
          Contact contact = new Contact();
          SubmittedForm contactSubmittedForm = new SubmittedForm();
          SubmittedForm kycSubmittedForm = new SubmittedForm();
          List<CustomFieldValue> customFieldValues = new ArrayList<>();
          KycContact kycContact = new KycContact();
          kycContact.setIsPep(false);
          kycContact.setHaveReputationIssues(false);
          contact.setKyc(kycContact);
          List<ImportErrorDto> errorsList = new ArrayList<>();
          Row row = sheet.getRow(i);
          if (row.getFirstCellNum() < 0) {
            break;
          }
          for (int j = 0; j < colNumber; j++) {
            ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
            this.setContactFieldFromCell(sheet, info, contact, address, mainMails, requiredHeaders, customFields, customFieldValues);
          }
          contactSubmittedForm.setCustomFieldValues(
              customFieldImportParameters.getCustomFieldValuesByParentModuleAndSectionNameList(CustomFormModulesEnum.CONTACT,
                  List.of("profile"), customFieldValues));
          kycSubmittedForm.setCustomFieldValues(
              customFieldImportParameters.getCustomFieldValuesByParentModuleAndSectionNameList(CustomFormModulesEnum.CONTACT,
                  List.of("kyc"), customFieldValues));
          kycContact.setSubmittedForm(kycSubmittedForm);
          contact.setKyc(kycContact);
          kycContact.setContact(contact);
          contact.setAddresses(Collections.singletonList(address));
          contact.setCreationDate(new Date());
          contact.setSubmittedForm(contactSubmittedForm);
          ImportInfoDto importInfo = new ImportInfoDto(i, errorsList);
          contacts.put(contact, importInfo);
        }
      }
    }
    return contacts;
  }

  public void setContactFieldFromCell(Sheet sheet, ImportInfo importInfo, Contact contact,
      Address address, List<String> mainMails, List<String> requiredHeaders, List<CustomField> customFields,
      List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(importInfo.getRowNum());
    Cell cell = row.getCell(importInfo.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(importInfo.getCellNum()).getStringCellValue()
        .trim().replace(" (*)", "");
    ImportErrorInfo errorInfo = ImportErrorInfo.builder()
        .importInfo(importInfo).colName(colName).cellValue(cellValue)
        .build();
    Pattern mailPattern = Pattern.compile(RegexConstants.EMAIL,
        Pattern.CASE_INSENSITIVE);
    importParameters.checkRequiredFields(errorInfo, requiredHeaders);

    if (!cellValue.trim().isEmpty()) {

      setContactOwners(contact, colName, errorInfo);
      if (colName.equalsIgnoreCase("first Name")) {
        contact.setFirstName(cellValue);
      } else if (colName.equalsIgnoreCase("Last Name")) {
        contact.setLastName(cellValue);
      } else if (colName.equalsIgnoreCase("Introduction date")) {
        Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
        contact.setIntroducedDate(date);
      } else if (colName.equalsIgnoreCase("how did we meet")) {
        contact.setHowDoWeMeet(cellValue);
      } else if (colName.equalsIgnoreCase("job title")) {
        contact.setJob(contactImportParameters.getJobTitle(errorInfo));
      } else if (colName.equalsIgnoreCase("main mail")) {
        setMainMail(contact, mainMails, mailPattern, cellValue, errorInfo);
      } else if (colName.equalsIgnoreCase("mails")) {
        setMail(contact, mainMails, cellValue, mailPattern, errorInfo);
      } else if (colName.equalsIgnoreCase("main phone")) {
        setMainPhone(contact, cellValue);
      } else if (colName.equalsIgnoreCase("phones")) {
        setPhones(contact, cellValue);
      } else if (colName.equalsIgnoreCase("Address")) {
        address.setAddress(cellValue);
      } else if (colName.equalsIgnoreCase("City")) {
        address.setCity(cellValue);
      } else if (colName.equalsIgnoreCase("country")) {
        address.setCountry(allGeneralImportParameters.getCountry(errorInfo));
      } else if (colName.equalsIgnoreCase("State")) {
        address.setState(cellValue);
      } else if (colName.equalsIgnoreCase("Zip code")) {
        address.setZip(cellValue);
      } else if (colName.equalsIgnoreCase("employed by")) {
        setEmployedBy(contact, errorInfo);
      } else if (colName.equalsIgnoreCase("introduced by")) {
        setIntroducedBy(importInfo, contact, row, errorInfo);
      }
    }
    setKycFields(contact, colName, cellValue, errorInfo);
    customFieldImportParameters.setCustomFieldsValuesFromCell(colName, cell, customFieldValues, customFields, errorInfo);
  }

  public void setKycFields(Contact contact, String colName, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {

    if (!cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("pep") && contact.getKyc() != null) {
        setIsPep(contact, cellValue, errorInfo);
      } else if (colName.equalsIgnoreCase("Have Reputation Issues") && contact.getKyc() != null) {
        setHaveReputationIssues(contact, cellValue, errorInfo);
      } else if (colName.equalsIgnoreCase("fatca Status") && contact.getKyc() != null) {
        setFatcaStatus(contact, cellValue, errorInfo);
      } else if (colName.equalsIgnoreCase("fatca description") && contact.getKyc() != null) {
        contact.getKyc().setFatcaDescription(cellValue);
      }
    }
    if (colName.equalsIgnoreCase("Pep description") && contact.getKyc() != null) {
      setPepDescription(contact, cellValue, errorInfo);
    } else if (colName.equalsIgnoreCase("Issues description") && contact.getKyc() != null) {
      setIssuesDescription(contact, cellValue, errorInfo);
    }
  }

  public void setIssuesDescription(Contact contact, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    if (Boolean.TRUE.equals(contact.getKyc().getHaveReputationIssues())) {
      if (cellValue.trim().isEmpty()) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      }
      contact.getKyc().setIssuesDescription(cellValue);
    } else {
      if (!cellValue.trim().isEmpty()) {
        errorInfo.setColName("Have Reputation Issues");
        errorInfo.setCellValue("Yes");
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      }
    }
  }

  public void setPepDescription(Contact contact, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    if (Boolean.TRUE.equals(contact.getKyc().getIsPep())) {
      if (cellValue.trim().isEmpty()) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      }
      contact.getKyc().setPepDescription(cellValue);
    } else {
      if (!cellValue.trim().isEmpty()) {
        errorInfo.setColName("Pep");
        errorInfo.setCellValue("Yes");
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      }
    }
  }

  public void setIntroducedBy(ImportInfo importInfo, Contact contact, Row row, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Cell introducersType = row.getCell(importInfo.getCellNum() - 1);
    if (introducersType == null || introducersType.getStringCellValue().trim().isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorInfo.setColName(errorInfo.getColName() + " type");
      errorHandler.handleError(errorInfo);
    } else {
      String introducersTypeValue = introducersType.getStringCellValue().trim();
      List<AfricinvestEntity> introducersEntities = accessRightsImportParameters.getUserContact(
          errorInfo, introducersTypeValue);
      contact.setIntroducers(introducersEntities);
    }
  }

  public void setIsPep(Contact contact, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    if (cellValue.equalsIgnoreCase("Yes")) {
      contact.getKyc().setIsPep(true);
    } else if (cellValue.equalsIgnoreCase("No")) {
      contact.getKyc().setIsPep(false);
    } else {
      errorInfo.setErrorType(ImportErrorType.YESNO);
      errorHandler.handleError(errorInfo);
    }
  }

  public void setContactOwners(Contact contact, String colName, ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    if (colName.equalsIgnoreCase("contact owner 1")) {
      AfricinvestEntity contactOwner1 = allGeneralImportParameters.getOwner(errorInfo);
      if (contactOwner1 != null) {
        contact.getContactOwner().add(contactOwner1);
        AfricinvestEntitySummary s = africinvestEntitySummaryRepository.findById(
            contactOwner1.getId()).orElse(null);
        contact.getContactOwnerShortcut().add(s);
      }
    } else if (colName.equalsIgnoreCase("contact owner 2")) {
      AfricinvestEntity contactOwner2 = allGeneralImportParameters.getOwner(errorInfo);
      if (contactOwner2 != null) {
        if (contact.getContactOwner().contains(contactOwner2)) {
          errorInfo.setErrorType(ImportErrorType.DUPLICATED);
          errorHandler.handleError(errorInfo);
        }
        contact.getContactOwner().add(contactOwner2);
        AfricinvestEntitySummary s = africinvestEntitySummaryRepository.findById(
            contactOwner2.getId()).orElse(null);
        contact.getContactOwnerShortcut().add(s);
      }
    } else if (colName.equalsIgnoreCase("contact owner 3")) {
      AfricinvestEntity contactOwner3 = allGeneralImportParameters.getOwner(errorInfo);
      if (contactOwner3 != null) {
        if (contact.getContactOwner().contains(contactOwner3)) {
          errorInfo.setErrorType(ImportErrorType.DUPLICATED);
          errorHandler.handleError(errorInfo);
        }
        contact.getContactOwner().add(contactOwner3);
        AfricinvestEntitySummary s = africinvestEntitySummaryRepository.findById(
            contactOwner3.getId()).orElse(null);
        contact.getContactOwnerShortcut().add(s);
      }
    }
  }

  public void setEmployedBy(Contact contact, ImportErrorInfo errorInfo)
      throws IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    Company company = accessRightsImportParameters.getCompany(errorInfo, true);
    if (company != null) {
      Long africInvSumId =
          company.getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR) ? company.getInvestor()
              .getId() : company.getId();
      AfricinvestEntitySummary s = africinvestEntitySummaryRepository.findById(africInvSumId)
          .orElse(null);
      if (s != null) {
        contact.setEmployerShortcut(s);
        contact.setEmployee(company);
        companyRepository.findById(s.getId()).ifPresent(comp -> comp.setParentGroup(
            comp.getParentGroup() != null ? comp.getParentGroup() : null));
      } else {
        errorInfo.setErrorType(ImportErrorType.NOTFOUND);
        errorHandler.handleError(errorInfo);
      }
    }
  }

  public void setHaveReputationIssues(Contact contact, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    if (cellValue.equalsIgnoreCase("Yes")) {
      contact.getKyc().setHaveReputationIssues(true);
    } else if (cellValue.equalsIgnoreCase("No")) {
      contact.getKyc().setHaveReputationIssues(false);
    } else {
      errorInfo.setErrorType(ImportErrorType.YESNO);
      errorHandler.handleError(errorInfo);
    }
  }

  public void setFatcaStatus(Contact contact, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    boolean fatcaStatusValueValid = false;
    if (EnumUtils.isValidEnum(FatcaStatusEnum.class, cellValue.replace(" ", "_"))) {
      fatcaStatusValueValid = true;
      contact.getKyc()
          .setFatcaStatusType(FatcaStatusEnum.valueOf(cellValue.replace(" ", "_")));
    }
    if (!fatcaStatusValueValid) {
      errorInfo.setErrorType(ImportErrorType.INVALID);
      errorHandler.handleError(errorInfo);
    }
  }

  public void setPhones(Contact contact, String cellValue) {
    String[] phones = cellValue.replace(" ", "").split(",");
    for (String phone : phones) {
      ContactInfo info = new ContactInfo();
      info.setValue(phone);
      info.setInfoType(ContactInfoEnum.PHONE);
      contact.getInfo().add(info);
    }
  }

  public void setMainPhone(Contact contact, String cellValue) {
    ContactInfo info = new ContactInfo();
    info.setValue(cellValue);
    info.setMain(true);
    info.setInfoType(ContactInfoEnum.PHONE);
    contact.getInfo().add(info);
    contact.setMainPhone(cellValue);
  }

  public void setMail(Contact contact, List<String> mainMails, String cellValue, Pattern mailPattern, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    String[] mails = cellValue.replace(" ", "").split(",");
    for (String mail : mails) {
      Matcher mat = mailPattern.matcher(mail);
      if (!mat.matches()) {
        errorInfo.setErrorType(ImportErrorType.INVALID);
        errorHandler.handleError(errorInfo);
      } else if (mainMails.contains(mail)) {
        errorInfo.setErrorType(ImportErrorType.DUPLICATED);
        errorHandler.handleError(errorInfo);
      } else if (!mail.isEmpty()) {
        mainMails.add(mail);
      }
      ContactInfo info = new ContactInfo();
      info.setValue(mail);
      info.setInfoType(ContactInfoEnum.EMAIL);
      contact.getInfo().add(info);
    }
  }

  public void setMainMail(Contact contact, List<String> mainMails, Pattern mailPattern, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Matcher mat = mailPattern.matcher(cellValue);
    if (!mat.matches()) {
      errorInfo.setErrorType(ImportErrorType.INVALID);
      errorHandler.handleError(errorInfo);
    } else if (contactRepository.countMail(cellValue) > 0 || mainMails.contains(cellValue)) {
      errorInfo.setErrorType(ImportErrorType.DUPLICATED);
      errorHandler.handleError(errorInfo);
    } else if (!cellValue.isEmpty()) {
      mainMails.add(cellValue);
    }
    ContactInfo info = new ContactInfo();
    info.setValue(cellValue);
    info.setMain(true);
    info.setInfoType(ContactInfoEnum.EMAIL);
    contact.getInfo().add(info);
    contact.setMainMail(cellValue);
  }

}
