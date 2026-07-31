package com.africinvest.migration.partitions.bloc34;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.repository.crm.ContactInfoRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

public class V1_206_0__migrateContactInfos extends
    BaseJavaMigration {

  private final ContactRepository contactRepository = SpringUtility.getBean(
      ContactRepository.class);

  private final ContactInfoRepository contactInfoRepository = SpringUtility.getBean(
      ContactInfoRepository.class);

  public List<Contact> getAllContacts() {
    return contactRepository.findAll();
  }

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    updateContactInfos();
  }

  public void updateContactInfos() {
    List<Contact> allContacts = getAllContacts();

    for (Contact contact : allContacts) {
      updateMainInfo(contact, ContactInfoEnum.EMAIL, contact.getMainMail(), contact.getMails());
      updateMainInfo(contact, ContactInfoEnum.PHONE, contact.getMainPhone(), contact.getPhones());
    }
  }

  private void updateMainInfo(Contact contact, ContactInfoEnum infoType, String mainInfoValue, List<String> infos) {
    List<String> contactInfosValues = contact.getInfo().stream()
        .map(ContactInfo::getValue)
        .collect(Collectors.toList());


    if (mainInfoValue != null && !contactInfosValues.contains(mainInfoValue)) {
      if (isContactInfoContainingMain(contact, infoType)) {
        contact.getInfo().stream()
            .filter(info -> info.getInfoType().equals(infoType))
            .forEach(info -> info.setMain(false));
      }

      ContactInfo mainInfo = new ContactInfo(mainInfoValue, true, infoType);
      contactInfosValues.add(mainInfo.getValue());
      contact.getInfo().add(mainInfo);
    }

    infos.stream()
        .filter(value -> !contactInfosValues.contains(value))
        .map(value -> new ContactInfo(value, !isContactInfoContainingMain(contact, infoType), infoType))
        .forEach(newContactInfo -> {
          contactInfosValues.add(newContactInfo.getValue());
          contact.getInfo().add(newContactInfo);
        });

    List<ContactInfo> savedInfos = (List<ContactInfo>) contactInfoRepository.saveAll(contact.getInfo());

    contact.getInfo().clear();
    contact.getInfo().addAll(savedInfos);
  }

  private boolean isContactInfoContainingMain(Contact contact, ContactInfoEnum infoType) {
    return contact.getInfo().stream().filter(contactInfo -> contactInfo.getInfoType() != null)
        .anyMatch(info -> info.getInfoType().equals(infoType) && info.isMain());
  }


}
