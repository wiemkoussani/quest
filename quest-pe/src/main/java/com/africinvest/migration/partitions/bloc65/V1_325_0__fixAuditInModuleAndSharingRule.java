package com.africinvest.migration.partitions.bloc65;

import com.africinvest.erp.domain.accessRights.Module;
import com.africinvest.erp.domain.accessRights.SharingRule;
import com.africinvest.erp.repository.accessRights.ModuleRepository;
import com.africinvest.erp.repository.accessRights.SharingRuleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_325_0__fixAuditInModuleAndSharingRule extends BaseJavaMigration {

  private final SharingRuleRepository sharingRuleRepository = SpringUtility.getBean(SharingRuleRepository.class);
  private final ModuleRepository moduleRepository = SpringUtility.getBean(ModuleRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<SharingRule> rules = sharingRuleRepository.findAll();
    rules.forEach(rule -> {
      rule.setAuditField(Boolean.FALSE);
    });
    sharingRuleRepository.saveAll(rules);

    List<Module> modules = moduleRepository.findAll();
    modules.forEach(module -> {
      module.setAuditField(Boolean.FALSE);
    });
    moduleRepository.saveAll(modules);
  }
}
