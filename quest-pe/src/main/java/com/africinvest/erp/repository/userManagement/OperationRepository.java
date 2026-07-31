package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.Operation;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationRepository extends CrudRepository<Operation, Integer>,
    RevisionRepository<Operation, Integer, Integer> {

  public List<Operation> findAll();

  public Operation findByOperation(String operation);

  List<Operation> findByOperationIn(List<String> operationList);
}
