package com.africinvest.erp.service.Crm;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.dto.mailing.ContactMassMailDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.ContactNotFoundException;
import com.africinvest.erp.exception.InvestorNotFoundException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;


public interface IContactService {

  List<AfricinvestEntityDto> addContactToEntityMainContacts(
      List<AfricinvestEntityDto> contacts,
      Long entityId
  ) throws AfricinvestEntitySummaryNotFoundException, CompanyNotFoundException, InvestorNotFoundException;

  List<AfricinvestEntityDto> setContactsEmployer(
      List<AfricinvestEntityDto> contacts,
      Long companyId
  ) throws AfricinvestEntitySummaryNotFoundException, CompanyNotFoundException;

  public ContactDto getContact(Long id, Integer revisionId) throws ContactNotFoundException;

  ContactOverviewDto getContactOverview(Long id, Integer revisionId) throws ContactNotFoundException;


  @Transactional
  boolean isVisibleDocumentForLoggedUser();

  public void addContactsFromCSVFile(Long documentId);


  public void deleteContact(Long id);


  ContactGridDto getContactRevision(Contact contact);


  public KycContactDto saveKycContact(KycContactDto KycContact);


  boolean isVisibleForLoggedUser(ContactInfoEnum infoType, AIUser... user);

  Contact findContactFromRepository(Long contactId, Integer revisionNumber);

  void activateAuditForEmployedBy(Long id);

  List<ContactMassMailDto> getContactsForMassMailById(List<Long> ids);

  ContactMassMailDto getContactForMassMailById(Long Id);

}
