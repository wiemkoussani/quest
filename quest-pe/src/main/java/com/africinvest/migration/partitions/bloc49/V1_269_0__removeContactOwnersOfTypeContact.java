package com.africinvest.migration.partitions.bloc49;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.Transactional;

public class V1_269_0__removeContactOwnersOfTypeContact extends BaseJavaMigration {

  private final Environment env = SpringUtility.getBean(Environment.class);

  private final ContactRepository contactRepository = SpringUtility.getBean(
      ContactRepository.class
  );


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Contact> contacts = contactRepository.findAll();
    contacts.forEach(
        contact -> {
          contact.getContactOwner().removeIf(africinvestEntity -> africinvestEntity.getEntityType() == AfricinvestEntityEnumType.CONTACT);
          contact.getContactOwnerShortcut()
              .removeIf(africinvestEntitySummary -> africinvestEntitySummary.getType() == AfricinvestEntityEnumType.CONTACT);
        }
    );
    contactRepository.saveAll(contacts);
  }
}