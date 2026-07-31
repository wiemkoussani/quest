package com.africinvest.migration.partitions.bloc1_8;

import com.africinvest.erp.domain.commons.ConflictedOutlookContact;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.ConflictedOutlookContactRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_28_1__contactJobTitleMigration extends BaseJavaMigration {

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);
  private final ContactRepository contactRepository = SpringUtility.getBean(
      ContactRepository.class);
  private final ConflictedOutlookContactRepository conflictedOutlookContactRepository = SpringUtility.getBean(
      ConflictedOutlookContactRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Contact> contacts = contactRepository.findAll();
    List<ConflictedOutlookContact> conflictedOutlookContacts = conflictedOutlookContactRepository.findAll();
    Integer i = 1;
    for (Contact contact : contacts) {
      if (contact.getJobTitle() != null && !contact.getJobTitle().equals("")) {
        Parameter job = new Parameter();
        job.setType(ParameterTypeEnum.CONTACT_JOB);
        job.setActive(true);
        job.setValue(contact.getJobTitle());
        job.setSortRank(i);
        contact.setJob(parameterRepository.save(job));
        contactRepository.save(contact);
        i++;
      }
    }
    Integer j = 1;
    for (ConflictedOutlookContact conflictedOutlookContact : conflictedOutlookContacts) {
      if (conflictedOutlookContact.getJobTitle() != null && !conflictedOutlookContact.getJobTitle()
          .equals("")) {
        Parameter job = new Parameter();
        job.setType(ParameterTypeEnum.CONTACT_JOB);
        job.setActive(true);
        job.setValue(conflictedOutlookContact.getJobTitle());
        job.setSortRank(i);
        conflictedOutlookContact.setJob(parameterRepository.save(job));
        j++;
      }
    }

  }
}
