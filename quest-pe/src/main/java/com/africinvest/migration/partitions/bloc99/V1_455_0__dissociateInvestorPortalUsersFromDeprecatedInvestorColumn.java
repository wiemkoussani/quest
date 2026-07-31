package com.africinvest.migration.partitions.bloc99;

import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_455_0__dissociateInvestorPortalUsersFromDeprecatedInvestorColumn extends BaseJavaMigration {

  private final InvestorPortalUserRepository investorPortalUserRepository = SpringUtility.getBean(InvestorPortalUserRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<InvestorPortalUser> investorPortalUsers = investorPortalUserRepository.findAll();
    investorPortalUsers.stream().forEach(
        investorPortalUser -> investorPortalUser.setInvestor(null));

    investorPortalUserRepository.saveAll(investorPortalUsers);
  }

}

