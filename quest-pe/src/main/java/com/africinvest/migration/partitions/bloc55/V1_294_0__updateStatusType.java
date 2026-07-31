package com.africinvest.migration.partitions.bloc55;

import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.repository.workflow.CompanyStatusDefinitionRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_294_0__updateStatusType extends BaseJavaMigration {

  private final CompanyStatusDefinitionRepository companyStatusDefinitionRepository = SpringUtility.getBean(
      CompanyStatusDefinitionRepository.class);
  private final StatusRepository statusRepository = SpringUtility.getBean(
      StatusRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Status> statusList = new ArrayList<>();
    companyStatusDefinitionRepository.findAllByOrderByCreationDateDesc()
        .forEach(companyStatusDefinition -> {
          companyStatusDefinition.getCompanyStatusConfigList().forEach(companyStatusConfig -> {
            companyStatusConfig.getStagedStatuses()
                .forEach(status -> setStatusType(status, companyStatusConfig.getCompanyStatus(), statusList));
          });
        });
    statusRepository.saveAll(statusList);
    statusList.clear();
    statusRepository.findByRelatedConcreteStatusNull().forEach(status -> {
      status.setRelatedConcreteStatus(DealStatusEnum.PIPELINE);
    });
    statusRepository.saveAll(statusList);
  }

  public void setStatusType(Status status, CompanyDynamicStatusEnum statusType, List<Status> statusList) {
    if (status.getRelatedConcreteStatus() != null) {
      return;
    }
    status.setRelatedConcreteStatus(DealStatusEnum.valueOf(statusType.toString()));
    statusList.add(status);
  }
}
