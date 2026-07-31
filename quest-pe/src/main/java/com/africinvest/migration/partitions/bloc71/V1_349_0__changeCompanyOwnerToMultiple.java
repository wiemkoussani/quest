package com.africinvest.migration.partitions.bloc71;

import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.task.TaskFormCompanyFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_349_0__changeCompanyOwnerToMultiple extends BaseJavaMigration {


  private final CompanyRepository companyRepository = SpringUtility.getBean(CompanyRepository.class);
  private final TaskFormCompanyFieldsRepository taskFormCompanyFieldsRepository = SpringUtility.getBean(
      TaskFormCompanyFieldsRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    companyRepository.findAll().forEach(company -> {
      if (company.getCompanyOwner() != null) {
        company.getCompanyOwners().add(company.getCompanyOwner());
      }
    });

    taskFormCompanyFieldsRepository.findAll().forEach(task -> {
      if (task.getCompanyOwner() != null) {
        task.getCompanyOwners().add(task.getCompanyOwner());
      }
    });

  }
}
