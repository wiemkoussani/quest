package com.africinvest.erp.service.impl.exportExcelCSV.contacts;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.ExportUtils;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ContactCellBuilder implements ICellBuilder<ContactGridDto> {

  public static final String FirstNameKey = "CONTACTS.TABLE.FIRST_NAME";
  public static final String LastNameKey = "CONTACTS.TABLE.LAST_NAME";
  public static final String CompanyKey = "CONTACTS.TABLE.COMPANY";
  public static final String TypeKey = "CONTACTS.TABLE.TYPE";
  public static final String JobKey = "CONTACTS.TABLE.JOB";
  public static final String MailKey = "CONTACTS.TABLE.EMAIL";
  public static final String PhoneKey = "CONTACTS.TABLE.PHONE";
  public static final String ContactOwnerKey = "CONTACTS.TABLE.CONTACT_OWNER";

  private final IExportBuilder csvExportBuilder;

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Override
  public List<String> createCellsValue(
      ContactGridDto contact, List<ExportVisibilityDto> exportVisibilityDtoList) {
    createCellForFirstName(contact, exportVisibilityDtoList);
    createCellForJob(contact, exportVisibilityDtoList);
    createCellForCompany(contact, exportVisibilityDtoList);
    createCellForContactOwner(contact, exportVisibilityDtoList);
    createCellForType(contact, exportVisibilityDtoList);
    createCellForLastName(contact, exportVisibilityDtoList);
    createCellForMail(contact, exportVisibilityDtoList);
    createCellForPhone(contact, exportVisibilityDtoList);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityDtoList);
  }

  private void createCellForContactOwner(
      ContactGridDto contact, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String contactOwnerName =
        contact.getContactOwner() == null || contact.getContactOwner().isEmpty()
            ? ""
            : contact.getContactOwner().stream()
                .map(AfricinvestEntityDto::getName)
                .filter(name -> name != null && !name.isEmpty())
                .collect(Collectors.joining(", \n"));

    String contactOwner =
        contactOwnerName == null ? "" : ExportUtils.csvInjectionProtection(contactOwnerName);

    this.csvExportBuilder.AddCellValue(contactOwner, this.ContactOwnerKey, exportVisibilityDtoList);
  }

  private void createCellForPhone(
      ContactGridDto contact, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String phoneCell =
        contact.getPhone() == null ? "" :   "=\"" + contact.getPhone() + "\"" ;

    this.csvExportBuilder.AddCellValue(phoneCell, this.PhoneKey, exportVisibilityDtoList);
  }

  private void createCellForMail(
      ContactGridDto contact, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String mailCell =
        contact.getEmail() == null ? "" : ExportUtils.csvInjectionProtection(contact.getEmail());
    this.csvExportBuilder.AddCellValue(mailCell, this.MailKey, exportVisibilityDtoList);
  }

  private void createCellForType(
      ContactGridDto contact, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String type = contact.getEmployee() != null ? contact.getEmployee().getSubType() : null;
    String typeCell = type == null ? "" : ExportUtils.csvInjectionProtection(type);

    this.csvExportBuilder.AddCellValue(typeCell, this.TypeKey, exportVisibilityDtoList);
  }

  private void createCellForCompany(
      ContactGridDto contact, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String companyName = contact.getEmployee() == null ? null : contact.getEmployee().getName();
    String companyCell = companyName == null ? "" : ExportUtils.csvInjectionProtection(companyName);

    this.csvExportBuilder.AddCellValue(companyCell, this.CompanyKey, exportVisibilityDtoList);
  }

  private void createCellForLastName(
      ContactGridDto contact, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String lastNameCell =
        contact.getLastName() == null
            ? ""
            : ExportUtils.csvInjectionProtection(contact.getLastName());
    this.csvExportBuilder.AddCellValue(lastNameCell, this.LastNameKey, exportVisibilityDtoList);
  }

  private void createCellForJob(
      ContactGridDto contact, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String jobTitle =
        contact.getJobTitle() == null
            ? ""
            : ExportUtils.csvInjectionProtection(contact.getJobTitle().getValue());
    this.csvExportBuilder.AddCellValue(jobTitle, this.JobKey, exportVisibilityDtoList);
  }

  private void createCellForFirstName(
      ContactGridDto contact, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String firstNameCell =
        contact.getFirstName() == null
            ? ""
            : ExportUtils.csvInjectionProtection(contact.getFirstName());

    this.csvExportBuilder.AddCellValue(firstNameCell, this.FirstNameKey, exportVisibilityDtoList);
  }
}
