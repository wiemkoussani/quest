package com.africinvest.migration.partitions.bloc14;

import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_136_0__changeContactHideOperationsToShow extends BaseJavaMigration {

  private final static String SHOW_EMAIL_OPERATION = "showPrivateEmail";
  private final static String SHOW_PHONE_OPERATION = "showPrivatePhone";
  private final static String SHOW_DOCUMENT_OPERATION = "showPrivateDocument";

  private final static String HIDE_EMAIL_OPERATION = "hidePrivateEmail";
  private final static String HIDE_PHONE_OPERATION = "hidePrivatePhone";
  private final static String HIDE_DOCUMENT_OPERATION = "hidePrivateDocument";
  private final OperationRepository operationRepository = SpringUtility.getBean(
      OperationRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    replace(HIDE_EMAIL_OPERATION, SHOW_EMAIL_OPERATION);
    replace(HIDE_PHONE_OPERATION, SHOW_PHONE_OPERATION);
    replace(HIDE_DOCUMENT_OPERATION, SHOW_DOCUMENT_OPERATION);
  }

  void replace(String oldS, String newS) {
    Operation operation = operationRepository.findByOperation(oldS);
    if (operation == null) {
      return;
    }
    operation.setOperation(newS);
    operationRepository.save(operation);
  }

}
