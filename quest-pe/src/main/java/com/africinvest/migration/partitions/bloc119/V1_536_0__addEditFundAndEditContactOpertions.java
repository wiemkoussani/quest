package com.africinvest.migration.partitions.bloc119;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

public class V1_536_0__addEditFundAndEditContactOpertions extends BaseJavaMigration {

  private final OperationRepository operationRepository = SpringUtility.getBean(
          OperationRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {

    List<Operation> listOperations = operationRepository.findAll();
    List<Operation> operationsToBeSaved=new ArrayList<>();
    Operation editFund =new Operation("editFund");
    addOperation(editFund,listOperations,operationsToBeSaved);

    Operation editContact =new Operation("editContact");
    addOperation(editContact,listOperations,operationsToBeSaved);

    operationRepository.saveAll(operationsToBeSaved);





  }
  public  void addOperation( Operation operation ,List<Operation> listOperations, List<Operation> operationsToBeSaved)
  {
    if(listOperations.stream().noneMatch(op -> operation.getOperation().equals( op.getOperation())))
    {
      operationsToBeSaved.add(operation);
    }
  }


}
