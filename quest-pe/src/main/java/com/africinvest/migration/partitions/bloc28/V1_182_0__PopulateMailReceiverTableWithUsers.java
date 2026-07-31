package com.africinvest.migration.partitions.bloc28;

import com.africinvest.erp.domain.quartzMail.MailReceiver;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.quartzMail.MailReceiverRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.CompanyPortalUserRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_182_0__PopulateMailReceiverTableWithUsers extends BaseJavaMigration {

  private final AIUserRepository aiUserRepository = SpringUtility.getBean(AIUserRepository.class);
  private final InvestorPortalUserRepository investorPortalUserRepository =
      SpringUtility.getBean(InvestorPortalUserRepository.class);
  private final CompanyPortalUserRepository companyPortalUserRepository =
      SpringUtility.getBean(CompanyPortalUserRepository.class);
  private final ContactRepository contactRepository =
      SpringUtility.getBean(ContactRepository.class);

  private final MailReceiverRepository mailReceiverRepository =
      SpringUtility.getBean(MailReceiverRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    aiUserRepository.findAll().forEach(user -> mailReceiverRepository.save(new MailReceiver(user)));
    investorPortalUserRepository
        .findAll()
        .forEach(
            investorPortalUser ->
                mailReceiverRepository.save(new MailReceiver(investorPortalUser)));
    companyPortalUserRepository
        .findAll()
        .forEach(
            companyPortalUser -> mailReceiverRepository.save(new MailReceiver(companyPortalUser)));
    contactRepository
        .findAll()
        .forEach(contact -> mailReceiverRepository.save(new MailReceiver(contact)));
  }
}
