package com.africinvest.migration.partitions.bloc21;

import com.africinvest.erp.domain.workflow.TaskFormFields;
import com.africinvest.erp.repository.task.TaskFormFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_158_0__changeRevenueAndSalariesFromTaskFormDealFieldsToTaskFormCompanyFields extends
    BaseJavaMigration {


  private final TaskFormFieldsRepository taskFormFieldsRepository = SpringUtility.getBean(
      TaskFormFieldsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    List<TaskFormFields> taskFormFields = taskFormFieldsRepository.findAll();

    taskFormFields.stream().forEach(taskFormField -> {
      taskFormField.getCompanyFields().setRevenue(taskFormField.getDealFields().getRevenue());
      taskFormField.getCompanyFields().setSalaries(taskFormField.getDealFields().getSalaries());
    });
    taskFormFieldsRepository.saveAll(taskFormFields);

  }
}
