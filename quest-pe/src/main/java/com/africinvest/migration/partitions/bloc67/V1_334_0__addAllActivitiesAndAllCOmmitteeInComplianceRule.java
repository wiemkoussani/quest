package com.africinvest.migration.partitions.bloc67;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.complianceRule.ComplianceEntity;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.domain.crm.Activity;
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

public class V1_334_0__addAllActivitiesAndAllCOmmitteeInComplianceRule extends BaseJavaMigration {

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
    map.put("activities", Activity.class.getCanonicalName());
    map.put("committee meetings ", CommitteeMeeting.class.getCanonicalName());
  }

  private ComplianceRule createAndSaveComplianceRule(ComplianceEntity complianceEntity, String label) {
    String labelToBeSaved = "All " + label;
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
