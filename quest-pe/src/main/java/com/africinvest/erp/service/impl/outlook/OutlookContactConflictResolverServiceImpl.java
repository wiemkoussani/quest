package com.africinvest.erp.service.impl.outlook;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ConflictedOutlookContactMapper;
import com.africinvest.erp.domain.commons.ConflictedOutlookContact;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.dto.crm.OutlookContactDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.repository.commons.ConflictedOutlookContactRepository;
import com.africinvest.erp.repository.crm.ContactInfoRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.service.outlook.IOutlookContactConflictResolverService;
import com.africinvest.erp.service.outlook.IOutlookService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OutlookContactConflictResolverServiceImpl implements
    IOutlookContactConflictResolverService {

  private final ContactRepository contactRepository;

  private final IOutlookService outlookService;

  private final ConflictedOutlookContactRepository conflictedOutlookContactRepository;

  private final ContactInfoRepository contactInfoRepository;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final ConflictedOutlookContactMapper conflictedOutlookContactMapper;

  @Override
  @Transactional
  public Long checkConflict(OutlookContactDto newContact) {
    List<Contact> contactsWithSameEmail = contactRepository.findConflictedContactByMainMail(
        ContactInfoEnum.EMAIL, newContact.getMainMail());
    List<Contact> contactsWithSameName = contactRepository.findByLastNameAndFirstName(
        newContact.getLastName(),
        newContact.getFirstName());
    if (!contactsWithSameEmail.isEmpty()) {
      return contactsWithSameEmail.get(0).getId();
    }
    if (!contactsWithSameName.isEmpty()) {
      return contactsWithSameName.get(0).getId();
    } else {
      return 0L;
    }
  }

  @Override
  @Transactional
  public void discardFirst(Long firstContactId, Long conflictContactId) {
    Contact firstContact = contactRepository.findById(firstContactId).orElse(null);
    ConflictedOutlookContact conflictContact = conflictedOutlookContactRepository.findById(
        conflictContactId).orElse(null);
    if (firstContact != null && conflictContact != null) {
      // if ((StringUtils.isBlank(firstContact.getFirstName()))
      // && StringUtils.isNotBlank(conflictContact.getFirstName()))
      // firstContact.setFirstName(conflictContact.getFirstName());
      // if ((StringUtils.isBlank(firstContact.getLastName()))
      // && StringUtils.isNotBlank(conflictContact.getLastName()))
      // conflictContact.setLastName(conflictContact.getLastName());
      // if ((firstContact.getEmployee().getId() == 0)
      // && (conflictContact.getEmployee().getId() != 0)) {
      // firstContact.setEmployee(conflictContact.getEmployee());
      // }
      // if ((StringUtils.isBlank(firstContact.getAddress()))
      // && StringUtils.isNotBlank(conflictContact.getAddress()))
      // firstContact.setAddress(conflictContact.getAddress());
      // if ((StringUtils.isBlank(firstContact.getJobTitle()))
      // && StringUtils.isNotBlank(conflictContact.getJobTitle()))
      // firstContact.setJobTitle(conflictContact.getJobTitle());
      // if ((StringUtils.isBlank(firstContact.getMainMail()))
      // && StringUtils.isNotBlank(conflictContact.getMainMail()))
      // firstContact.setMainMail(conflictContact.getMainMail());
      // if ((StringUtils.isBlank(firstContact.getMainPhone()))
      // && StringUtils.isNotBlank(conflictContact.getMainPhone()))
      // firstContact.setMainPhone(conflictContact.getMainPhone());
      Long id = firstContact.getId();
      firstContact = conflictedOutlookContactMapper.conflictedOutlookContactToContact(
          conflictContact);
      firstContact.setId(id);
      List<ContactInfo> contactInfoList = (List) contactInfoRepository.saveAll(
          firstContact.getInfo());
      firstContact.setInfo(contactInfoList);
      contactRepository.save(firstContact);
      conflictedOutlookContactRepository.delete(conflictContact);

    }
  }

  /*** the attributes map belong to the first contact */
  @Override
  @Transactional
  public void merge(Long firstContactId, Long conflictContactId,
      Map<String, Boolean> conflictContactAttributes) {
    Contact firstContact = contactRepository.findById(firstContactId).orElse(null);
    ConflictedOutlookContact conflictContact = conflictedOutlookContactRepository.findById(
        conflictContactId).orElse(null);
    if (firstContact != null && conflictContact != null) {

      if (conflictContactAttributes.get("firstName")) {
        firstContact.setFirstName(conflictContact.getFirstName());
      }
      if (conflictContactAttributes.get("lastName")) {
        firstContact.setLastName(conflictContact.getLastName());
      }
      if (conflictContactAttributes.get("employee")) {
        firstContact.setEmployee(conflictContact.getEmployee());
        firstContact.setEmployerShortcut(conflictContact.getEmployee().getSummary());
      }
      if (conflictContactAttributes.get("mainMail")) {
        if (!firstContact.getInfo().isEmpty() && firstContact.getInfo().stream()
            .filter(info -> info.getInfoType().equals(ContactInfoEnum.EMAIL)).findAny()
            .isPresent()) {
          firstContact.getInfo().removeIf(info -> info.getInfoType().equals(ContactInfoEnum.EMAIL));
        }
        ContactInfo info = new ContactInfo(conflictContact.getMainMail(), true,
            ContactInfoEnum.EMAIL);
        firstContact.getInfo().add(contactInfoRepository.save(info));
      }
      if (conflictContactAttributes.get("phone")) {
        firstContact.getInfo().forEach(e -> {
          if (e.getInfoType().equals(ContactInfoEnum.PHONE)) {
            e.setValue(conflictContact.getMainPhone());
          }
        });
        firstContact.setMainPhone(conflictContact.getMainPhone());
      }
      if (conflictContactAttributes.get("jobTitle")) {
        firstContact.setJob(conflictContact.getJob());
      }
      if (conflictContactAttributes.get("address")) {
        firstContact.setAddress(conflictContact.getAddress());
      }
    }

    if (firstContact.getAddress() != null && firstContact.getAddress().isEmpty()
        && conflictContact.getAddress() != null && !conflictContact.getAddress().isEmpty()) {
      firstContact.setAddress(conflictContact.getAddress());
    }
    conflictedOutlookContactRepository.deleteById(conflictContactId);
  }

  @Override
  @Transactional
  public void keepBoth(Long firstContactId, Long conflictContactId) {
    Contact firstContact = contactRepository.findById(firstContactId).orElse(null);
    ConflictedOutlookContact conflictContact = conflictedOutlookContactRepository.findById(
        conflictContactId).orElse(null);
    if (firstContact != null && conflictContact != null) {
      String oldEmail = null;
      for (ContactInfo info : firstContact.getInfo()) {
        if (info.getInfoType().equals(ContactInfoEnum.EMAIL) && info.isMain()) {
          oldEmail = info.getValue();
        }
      }
      if (!(oldEmail.equalsIgnoreCase(conflictContact.getMainMail()))) {
        Contact newContact = conflictedOutlookContactMapper.conflictedOutlookContactToContact(
            conflictContact);
        newContact.setCreationDate(new Date());
        List<ContactInfo> contactInfoList = (List) contactInfoRepository.saveAll(
            newContact.getInfo());
        newContact.setInfo(contactInfoList);
        contactRepository.save(newContact);
        conflictedOutlookContactRepository.delete(conflictContact);
      }
    }
  }

  @Override
  @Transactional
  public ConflictedOutlookContact saveOutlookContact(OutlookContactDto contactDto,
      Long conflictContactId) {
    ConflictedOutlookContact conflictedOutlookContact = conflictedOutlookContactMapper.outlookContactDtoToConflictedOutlookContact(
        contactDto);
    Contact identicalContact = contactRepository.findById(conflictContactId).orElse(null);
    conflictedOutlookContact.setIdenticalContact(identicalContact);
    conflictedOutlookContact.setCreationDate(new Date());
    return conflictedOutlookContactRepository.save(conflictedOutlookContact);
  }

  @Override
  @Transactional
  public void keepFirst(Long SecondContactId) {
    conflictedOutlookContactRepository.deleteById(SecondContactId);
  }

  @Override
  @Transactional
  public ContactDto getConflictContact(Long ContactId) {
    ConflictedOutlookContact conflictedOutlookContact = new ConflictedOutlookContact();
    conflictedOutlookContact = conflictedOutlookContactRepository.findById(ContactId).orElse(null);
    return conflictedOutlookContactMapper.conflictedOutlookContactToContactDto(
        conflictedOutlookContact);
  }

  @Override
  public ResultListWrapper<ContactGridDto> getContacts(int pageNumber, int itemPerPage) {
    List<ConflictedOutlookContact> conflictedContacts = conflictedOutlookContactRepository
        .findAll(PageRequest.of(pageNumber - 1, itemPerPage)).getContent();
    List<ContactGridDto> contacts = new ArrayList<ContactGridDto>();
    for (ConflictedOutlookContact conflictedContact : conflictedContacts) {
      ContactGridDto contact =
          conflictedOutlookContactMapper.conflictedOutlookContactToContactGridDto(
              conflictedContact);
      contacts.add(contact);
    }
    Long count = conflictedOutlookContactRepository.count();
    return new ResultListWrapper<ContactGridDto>(count, contacts);
  }

}
