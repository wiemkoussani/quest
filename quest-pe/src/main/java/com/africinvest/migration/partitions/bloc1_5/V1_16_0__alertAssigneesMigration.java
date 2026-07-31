package com.africinvest.migration.partitions.bloc1_5;

import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.enumerations.AssigneeTypeEnum;
import com.africinvest.erp.repository.commons.AlertAssigneeRepository;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_16_0__alertAssigneesMigration extends BaseJavaMigration {

  private final AlertRepository alertRepository = SpringUtility.getBean(AlertRepository.class);
  private final AlertAssigneeRepository alertAssigneeRepository = SpringUtility.getBean(
      AlertAssigneeRepository.class);
  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Alert> alerts = alertRepository.findAll();
    alerts.stream().forEach(alert -> {
      if (alert.getFund() != null && alert.getCompany() != null) {
        System.out.println("*************" + alert.getFund().getId() + alert.getCompany().getId()
        );
        Deal deal = dealRepository.findDealByFundIdAndCompanyId(alert.getFund().getId(),
            alert.getCompany().getId());

        if (deal != null) {
          alert.getAssignees().add(alertAssigneeRepository.save(
              new AlertAssignee(deal, AssigneeTypeEnum.DEAL_TEAM, deal.getDealName())));
          alert.getAssignees().add(alertAssigneeRepository.save(
              new AlertAssignee(deal.getDealOwner(), AssigneeTypeEnum.USER)));
        }
      }
    });
  }
}
