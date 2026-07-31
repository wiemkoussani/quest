package com.africinvest.migration.partitions.bloc42;

import static com.africinvest.erp.enumerations.AfricinvestEntityEnumType.INVESTOR;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_240_0__fixContactEmployedBy extends BaseJavaMigration {

  private final ContactRepository contactRepository = SpringUtility.getBean(
      ContactRepository.class
  );

  private final InvestorRepository investorRepository = SpringUtility.getBean(
      InvestorRepository.class
  );


  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class
  );


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Contact> contacts = contactRepository.findAll();
    contacts.stream().forEach(contact -> {
      if (contact.getEmployerShortcut() != null && contact.getEmployerShortcut().getType() == INVESTOR) {
        AfricinvestEntitySummary companySummary = investorRepository.findById(contact.getEmployerShortcut().getId()).get()
            .getInvestorEntity();
        contact.setEmployee(companySummary.getAfricinvestEntity());
        contact.setEmployerShortcut(companySummary);
      }
    });
    contactRepository.saveAll(contacts);
  }
}