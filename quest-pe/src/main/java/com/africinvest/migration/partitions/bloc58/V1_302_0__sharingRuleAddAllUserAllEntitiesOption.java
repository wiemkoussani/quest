package com.africinvest.migration.partitions.bloc58;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.complianceRule.ComplianceEntity;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceRuleRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.migration.SpringUtility;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_302_0__sharingRuleAddAllUserAllEntitiesOption extends BaseJavaMigration {

  private final ComplianceEntityRepository complianceEntityRepository = SpringUtility.getBean(
      ComplianceEntityRepository.class);
  private final ComplianceRuleRepository complianceRuleRepository = SpringUtility.getBean(
      ComplianceRuleRepository.class);
  private final AIUserRepository userRepository = SpringUtility.getBean(
      AIUserRepository.class);

  HashMap<String, String> map = new HashMap<>();

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    initMap();
    for (Map.Entry<String, String> entry : map.entrySet()) {
      ComplianceEntity complianceEntity = complianceEntityRepository.findByClassPath(entry.getValue());
      ComplianceRule complianceRule = createAndSaveComplianceRule(complianceEntity, entry.getKey());
    }
  }

  public void initMap() {
    map.put("contacts", Contact.class.getCanonicalName());
    map.put("companies", Company.class.getCanonicalName());
    map.put("investors", Investor.class.getCanonicalName());
    map.put("funds", Fund.class.getCanonicalName());
    map.put("deals", Deal.class.getCanonicalName());
    map.put("users", AIUser.class.getCanonicalName());
  }

  private ComplianceRule createAndSaveComplianceRule(ComplianceEntity complianceEntity, String label) {
    String labelToBeSaved = "All" + label;
    ComplianceRule rule = complianceRuleRepository.findByLabel(label).orElse(null);
    if (rule != null) {
      return rule;
    }
    ComplianceRule complianceRule = new ComplianceRule();
    complianceRule.setScope(complianceEntity);
    complianceRule.setLabel(labelToBeSaved);
    List<AIUser> superAdmins = userRepository.findBySuperAdminTrueAndDisabledFalse();
    if (!superAdmins.isEmpty()) {
      complianceRule.setUser(superAdmins.get(0));
    }
    return complianceRuleRepository.save(complianceRule);
  }


}
