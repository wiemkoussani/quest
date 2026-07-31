package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.dto.committee.CommitteeOperationDto;
import com.africinvest.erp.dto.userManagement.OperationDto;
import java.util.List;
import java.util.Map;

public interface IOperationsService {


  public Map<String, CommitteeOperationDto> getCommitteeOperationsMap();

  public List<CommitteeOperationDto> getCommitteeOperations();

  List<CommitteeOperationDto> getCurrentCommitteeOperations();

  Map<String, OperationDto> getOperations();

  void splitAddEditMigration(String oldOperation, String newOperation);
}
